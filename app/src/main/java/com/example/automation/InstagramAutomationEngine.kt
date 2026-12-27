package com.example.automation

import com.example.data.model.AutomationMode
import com.example.data.model.AutomationSettings
import com.example.data.model.ProfileFollowTarget
import org.json.JSONArray
import java.util.Locale

/**
 * Generates origin-locked JavaScript runners injected solely inside the app's own
 * Instagram WebView (no AccessibilityService or external app hooks).
 */
object InstagramAutomationEngine {

    /**
     * Hooks localStorage.setItem for "iu_last_scan_v1" (written by instagram_unfollower.js)
     * and shims clipboard writes so scan results sync into Room history automatically.
     */
    fun buildBridgeBootstrapJs(): String {
        return """
            (() => {
              try {
                if (location.hostname !== "www.instagram.com" || !window.TakipAnalizBridge) return;
                if (!window.__taClipboardReady) {
                  window.__taClipboardReady = true;
                  const writeBridge = (txt) => {
                    try {
                      window.TakipAnalizBridge.copyText(String(txt || ""));
                      return Promise.resolve();
                    } catch (e) {
                      return Promise.reject(e);
                    }
                  };
                  if (navigator.clipboard) {
                    navigator.clipboard.writeText = writeBridge;
                  } else {
                    Object.defineProperty(navigator, "clipboard", {
                      configurable: true,
                      value: { writeText: writeBridge }
                    });
                  }
                }
                if (!window.__taScanSyncReady) {
                  window.__taScanSyncReady = true;
                  const origSetItem = Storage.prototype.setItem;
                  Storage.prototype.setItem = function(key, value) {
                    origSetItem.apply(this, arguments);
                    try {
                      if (this === window.localStorage && key === "iu_last_scan_v1" && typeof value === "string") {
                        window.TakipAnalizBridge.saveLiveScan(value);
                      }
                    } catch (_) {}
                  };
                }
              } catch (_) {}
            })();
        """.trimIndent()
    }

    fun buildPullLastScanJs(): String {
        return """
            (() => {
              try {
                if (location.hostname !== "www.instagram.com" || !window.TakipAnalizBridge) return "not_ready";
                const raw = localStorage.getItem("iu_last_scan_v1");
                if (!raw) return "empty";
                window.TakipAnalizBridge.saveLiveScan(raw);
                return "synced";
              } catch (e) {
                return "error";
              }
            })();
        """.trimIndent()
    }

    fun buildStartAutomationJs(
        settings: AutomationSettings,
        dailyActionsUsed: Int,
        whitelist: Set<String>,
        overrideMode: String? = null,
        initialLikes: Int = 0,
        initialFeedLikes: Int = 0,
        initialStoryLikes: Int = 0,
        initialSkipped: Int = 0
    ): String {
        val wlArray = JSONArray()
        if (settings.skipWhitelisted) {
            whitelist.forEach { wlArray.put(it.trim().removePrefix("@").lowercase(Locale.ROOT)) }
        }
        val modeStr = overrideMode ?: when (settings.mode) {
            AutomationMode.FEED -> "FEED"
            AutomationMode.STORIES -> "STORIES"
            AutomationMode.COMBO -> "COMBO_STORIES"
            AutomationMode.PROFILE_FOLLOW -> "PROFILE_FOLLOW"
        }
        val targetListStr = if (settings.followTarget == ProfileFollowTarget.FOLLOWING) "following" else "followers"
        val cleanTargetUser = settings.targetUsername.trim().removePrefix("@").lowercase(Locale.ROOT)
        val remainingDaily = (settings.dailyLimit - dailyActionsUsed).coerceAtLeast(0)
        val totalSessionTarget = minOf(settings.sessionLimit, remainingDaily + initialLikes)
        val comboStoriesTarget = maxOf(1, (totalSessionTarget + 1) / 2)
        val minMs = settings.minDelaySec.coerceAtLeast(3) * 1000
        val maxMs = settings.maxDelaySec.coerceAtLeast(settings.minDelaySec.coerceAtLeast(3)) * 1000
        val breakEvery = settings.breakEveryN.coerceIn(2, 50)
        val breakDurationMs = settings.breakDurationSec.coerceIn(10, 180) * 1000

        return """
            (() => {
              if (location.hostname !== "www.instagram.com") {
                try {
                  window.TakipAnalizBridge?.onAutomationEvent(JSON.stringify({
                    type: "ERROR",
                    username: "",
                    detail: "Önce www.instagram.com sayfasını açın."
                  }));
                } catch (_) {}
                return;
              }

              if (window.__taAuto && typeof window.__taAuto.stop === "function") {
                window.__taAuto.stop(true);
              }

              const CONFIG = {
                mode: "$modeStr",
                followTarget: "$targetListStr",
                targetUsername: "$cleanTargetUser",
                sessionLimit: $totalSessionTarget,
                comboStoriesTarget: $comboStoriesTarget,
                dailyLimit: ${settings.dailyLimit},
                dailyUsedStart: $dailyActionsUsed,
                minDelayMs: $minMs,
                maxDelayMs: $maxMs,
                autoBreakEnabled: ${settings.autoBreakEnabled},
                breakEveryN: $breakEvery,
                breakDurationMs: $breakDurationMs,
                whitelist: new Set($wlArray),
                skipWhitelisted: ${settings.skipWhitelisted}
              };

              const state = {
                running: true,
                paused: false,
                likes: $initialLikes,
                feedLikes: $initialFeedLikes,
                storyLikes: $initialStoryLikes,
                follows: 0,
                skipped: $initialSkipped,
                actionsSinceBreak: 0,
                storyOpenAttempts: 0,
                listOpenAttempts: 0,
                scrollIdleCount: 0,
                timer: null,
                verifyTimer: null,
                countdownTimer: null,
                seenKeys: new Set()
              };

              const emit = (type, username, detail, extra) => {
                try {
                  window.TakipAnalizBridge?.onAutomationEvent(JSON.stringify({
                    type,
                    username: String(username || ""),
                    detail: String(detail || ""),
                    sessionLikes: state.likes,
                    sessionFeedLikes: state.feedLikes,
                    sessionStoryLikes: state.storyLikes,
                    sessionFollows: state.follows,
                    sessionSkipped: state.skipped,
                    nextSeconds: extra?.nextSeconds || 0
                  }));
                } catch (_) {}
              };

              const clearTimers = () => {
                if (state.timer) { clearTimeout(state.timer); state.timer = null; }
                if (state.verifyTimer) { clearTimeout(state.verifyTimer); state.verifyTimer = null; }
                if (state.countdownTimer) { clearInterval(state.countdownTimer); state.countdownTimer = null; }
              };

              const stop = (silent) => {
                state.running = false;
                state.paused = false;
                clearTimers();
                if (!silent) {
                  const summary = CONFIG.mode === "PROFILE_FOLLOW"
                    ? "Otomasyon durduruldu (" + state.follows + " takip)."
                    : "Otomasyon durduruldu (" + state.likes + " beğeni).";
                  emit("INFO", "", summary);
                }
              };

              const currentDoneCount = () => CONFIG.mode === "PROFILE_FOLLOW" ? state.follows : state.likes;

              const checkBlocked = () => {
                const bodyText = (document.body?.innerText || "").slice(0, 7000).toLowerCase();
                if (
                  bodyText.includes("try again later") ||
                  bodyText.includes("daha sonra tekrar dene") ||
                  bodyText.includes("action blocked") ||
                  bodyText.includes("eylem engellendi") ||
                  bodyText.includes("we restrict certain activity") ||
                  bodyText.includes("belirli işlemleri kısıtlıyoruz") ||
                  bodyText.includes("limit how often")
                ) {
                  emit("BLOCKED", "", "Instagram kısıtlama uyarısı algılandı; otomasyon güvenli olarak durduruldu.");
                  stop(true);
                  return true;
                }
                return false;
              };

              const scheduleNext = (delayMs, label) => {
                if (state.timer) { clearTimeout(state.timer); state.timer = null; }
                if (state.countdownTimer) { clearInterval(state.countdownTimer); state.countdownTimer = null; }
                let remaining = Math.max(1, Math.ceil(delayMs / 1000));
                emit("INFO", "", label, { nextSeconds: remaining });
                state.countdownTimer = setInterval(() => {
                  if (!state.running || state.paused) {
                    clearInterval(state.countdownTimer);
                    state.countdownTimer = null;
                    return;
                  }
                  remaining = Math.max(0, remaining - 1);
                  emit("TICK", "", label, { nextSeconds: remaining });
                }, 1000);
                state.timer = setTimeout(() => {
                  if (state.timer) { clearTimeout(state.timer); state.timer = null; }
                  if (state.countdownTimer) { clearInterval(state.countdownTimer); state.countdownTimer = null; }
                  if (state.running && !state.paused) step();
                }, delayMs);
              };

              const randDelay = () =>
                Math.floor(Math.random() * (CONFIG.maxDelayMs - CONFIG.minDelayMs + 1)) + CONFIG.minDelayMs;

              const scheduleWithBreakCheck = (normalLabel) => {
                state.actionsSinceBreak += 1;
                if (CONFIG.autoBreakEnabled && state.actionsSinceBreak >= CONFIG.breakEveryN && currentDoneCount() < CONFIG.sessionLimit) {
                  state.actionsSinceBreak = 0;
                  scheduleNext(CONFIG.breakDurationMs, "Akıllı mola: dinleniliyor…");
                } else {
                  scheduleNext(randDelay(), normalLabel);
                }
              };

              const isVisible = (el) => {
                if (!el) return false;
                const r = el.getBoundingClientRect();
                if (r.width <= 0 || r.height <= 0) return false;
                const cs = window.getComputedStyle(el);
                return cs.display !== "none" && cs.visibility !== "hidden" && parseFloat(cs.opacity || "1") > 0.05;
              };

              const normalize = (raw) => String(raw || "").trim().toLowerCase();

              const isLikeLabel = (raw) => {
                const l = normalize(raw);
                return l === "like" || l === "beğen" || l === "begen";
              };

              const isUnlikeLabel = (raw) => {
                const l = normalize(raw);
                return l === "unlike" || l === "beğenmekten vazgeç" || l === "begenmekten vazgec" || l === "beğeniyi kaldır" || l === "beğenildi" || l === "liked";
              };

              const isRedColor = (raw) => {
                const c = normalize(raw).replace(/\s+/g, "");
                return c.includes("255,48,64") || c.includes("237,73,86") || c.includes("255,47,64") || c === "#ff3040" || c === "#ed4956" || c === "#ff2f40" || c === "rgb(255,0,52)";
              };

              const findClickableButton = (el) => {
                if (!el) return null;
                return el.closest('button, [role="button"]') || el.parentElement;
              };

              const getElementLabel = (el) => {
                if (!el) return "";
                const direct = el.getAttribute("aria-label");
                if (direct) return direct;
                const title = el.querySelector?.("title");
                if (title?.textContent) return title.textContent;
                return "";
              };

              const svgLooksRed = (svg) => {
                if (!svg) return false;
                if (isRedColor(svg.getAttribute("fill")) || isRedColor(svg.getAttribute("color"))) return true;
                try {
                  if (isRedColor(window.getComputedStyle(svg).color)) return true;
                  if (isRedColor(window.getComputedStyle(svg).fill)) return true;
                } catch (_) {}
                const paths = svg.querySelectorAll?.("path");
                if (paths) {
                  for (const p of paths) {
                    if (isRedColor(p.getAttribute("fill"))) return true;
                    try {
                      if (isRedColor(window.getComputedStyle(p).fill)) return true;
                    } catch (_) {}
                  }
                }
                return false;
              };

              const buttonLooksLiked = (btn) => {
                if (!btn) return false;
                if (isUnlikeLabel(getElementLabel(btn))) return true;
                const innerSvgs = btn.querySelectorAll?.("svg") || [];
                for (const svg of innerSvgs) {
                  if (isUnlikeLabel(svg.getAttribute("aria-label"))) return true;
                  const t = svg.querySelector?.("title");
                  if (t && isUnlikeLabel(t.textContent)) return true;
                  if (svgLooksRed(svg)) return true;
                }
                return false;
              };

              const findLikeControlInRoot = (root) => {
                const scope = root || document;
                let likeBtn = null;
                let unlikeBtn = null;

                const candidates = scope.querySelectorAll('svg[aria-label], svg title, button[aria-label], [role="button"][aria-label]');
                for (const node of candidates) {
                  const rawLabel = node.tagName.toLowerCase() === "title" ? node.textContent : node.getAttribute("aria-label");
                  if (!isLikeLabel(rawLabel) && !isUnlikeLabel(rawLabel)) continue;
                  const targetEl = node.tagName.toLowerCase() === "title" ? (node.parentElement || node) : node;
                  if (!isVisible(targetEl)) continue;
                  const btn = findClickableButton(targetEl);
                  if (!btn || !isVisible(btn)) continue;
                  if (isUnlikeLabel(rawLabel) || buttonLooksLiked(btn)) {
                    if (!unlikeBtn) unlikeBtn = btn;
                  } else if (isLikeLabel(rawLabel)) {
                    if (!likeBtn) likeBtn = btn;
                  }
                }
                return { likeBtn, unlikeBtn };
              };

              const activateElement = (el, strongDispatch) => {
                try {
                  el.focus?.({ preventScroll: true });
                } catch (_) {}
                if (!strongDispatch) {
                  el.click();
                } else {
                  const r = el.getBoundingClientRect();
                  const opts = { bubbles: true, cancelable: true, view: window, clientX: r.left + r.width / 2, clientY: r.top + r.height / 2 };
                  try { el.dispatchEvent(new PointerEvent("pointerdown", opts)); } catch (_) {}
                  try { el.dispatchEvent(new MouseEvent("mousedown", opts)); } catch (_) {}
                  try { el.dispatchEvent(new PointerEvent("pointerup", opts)); } catch (_) {}
                  try { el.dispatchEvent(new MouseEvent("mouseup", opts)); } catch (_) {}
                  el.click();
                }
              };

              const getFeedAuthor = (container) => {
                if (!container) return "";
                const anchors = container.querySelectorAll('header a[href^="/"], a[href^="/"][role="link"]');
                const reserved = new Set(["explore", "reels", "stories", "direct", "accounts", "p", "reel"]);
                for (const a of anchors) {
                  const href = a.getAttribute("href") || "";
                  const m = /^\/([A-Za-z0-9._]{1,30})\/?$/.exec(href.split("?")[0]);
                  if (m && !reserved.has(m[1].toLowerCase())) {
                    return m[1].toLowerCase();
                  }
                }
                return "";
              };

              const getStoryAuthor = () => {
                const m = /^\/stories\/([A-Za-z0-9._]{1,30})\//i.exec(location.pathname);
                return m ? m[1].toLowerCase() : "";
              };

              const getStorySlideKey = () => {
                const videoSrc = document.querySelector('video[src]')?.getAttribute("src") || "";
                const imgSrc = Array.from(document.querySelectorAll('img[src]'))
                  .filter(img => {
                    const r = img.getBoundingClientRect();
                    return r.width > 180 && r.height > 200;
                  })
                  .map(img => img.getAttribute("src") || "")[0] || "";
                return location.pathname + "|" + (videoSrc || imgSrc || "slide");
              };

              const triggerLikeClick = (btn, mode, author, key, onAfter) => {
                let attempt = 0;
                const checkConfirm = () => {
                  if (!state.running) return;
                  attempt += 1;
                  const confirmed = !btn.isConnected || buttonLooksLiked(btn);
                  if (confirmed) {
                    state.seenKeys.add(key);
                    state.likes += 1;
                    if (mode === "STORIES") {
                      state.storyLikes += 1;
                      emit("STORY_LIKE", author || "hikaye", "Hikaye beğenildi (" + state.likes + "/" + CONFIG.sessionLimit + ").");
                    } else {
                      state.feedLikes += 1;
                      emit("FEED_LIKE", author || "gönderi", "Gönderi beğenildi (" + state.likes + "/" + CONFIG.sessionLimit + ").");
                    }
                    if (state.likes >= CONFIG.sessionLimit) {
                      emit("LIMIT_REACHED", "", "Beğeni limitine ulaşıldı (" + state.likes + " beğeni).");
                      stop(true);
                      return;
                    }
                    if (CONFIG.mode === "COMBO_STORIES" && state.storyLikes >= CONFIG.comboStoriesTarget) {
                      emit("COMBO_NEXT_FEED", "", "Hikayeler tamamlandı (" + state.storyLikes + "), gönderilere geçiliyor…");
                      stop(true);
                      return;
                    }
                    onAfter(true);
                    return;
                  }
                  if (attempt === 1) {
                    // Retry once with full pointer event sequence only if heart has NOT flipped
                    try { activateElement(btn, true); } catch (_) {}
                    state.verifyTimer = setTimeout(checkConfirm, 450);
                  } else if (attempt === 2) {
                    state.verifyTimer = setTimeout(checkConfirm, 500);
                  } else {
                    emit("INFO", author || "", "Beğeni durumu doğrulanamadı, sıradakine geçiliyor…");
                    state.seenKeys.add(key);
                    onAfter(false);
                  }
                };

                try {
                  activateElement(btn, false);
                } catch (_) {
                  try { activateElement(btn, true); } catch (__) {}
                }
                state.verifyTimer = setTimeout(checkConfirm, 380);
              };

              // ---- FEED AUTO-LIKE ----
              const findFeedContainers = () => {
                const articles = Array.from(document.querySelectorAll("article")).filter(isVisible);
                if (articles.length > 0) return articles;
                const main = document.querySelector("main") || document.body;
                const btns = Array.from(main.querySelectorAll('svg[aria-label], svg title, button[aria-label], [role="button"][aria-label]'))
                  .filter(n => {
                    const raw = n.tagName.toLowerCase() === "title" ? n.textContent : n.getAttribute("aria-label");
                    return isLikeLabel(raw) || isUnlikeLabel(raw);
                  });
                const seen = new Set();
                const containers = [];
                for (const b of btns) {
                  let node = b.closest("section, div");
                  for (let i = 0; i < 6 && node && node !== main; i++) {
                    if (node.querySelector('a[href*="/p/"], a[href*="/reel/"]')) break;
                    node = node.parentElement;
                  }
                  const target = node && node !== main ? node : b.closest("section");
                  if (target && !seen.has(target) && isVisible(target)) {
                    seen.add(target);
                    containers.push(target);
                  }
                }
                return containers;
              };

              const runFeedStep = () => {
                const containers = findFeedContainers();
                if (!containers.length) {
                  window.scrollBy({ top: 450, behavior: "smooth" });
                  scheduleNext(3000, "Ana sayfa gönderileri bekleniyor…");
                  return;
                }

                for (const article of containers) {
                  const rect = article.getBoundingClientRect();
                  if (rect.bottom < 40) continue;

                  const author = getFeedAuthor(article);
                  const postLink = article.querySelector('a[href*="/p/"], a[href*="/reel/"]')?.getAttribute("href") || "";
                  const postKey = postLink || (author + "_" + Math.round(window.scrollY + rect.top));
                  if (state.seenKeys.has(postKey)) continue;

                  const { likeBtn, unlikeBtn } = findLikeControlInRoot(article);
                  if (unlikeBtn && !likeBtn) {
                    state.seenKeys.add(postKey);
                    continue;
                  }

                  if (CONFIG.skipWhitelisted && author && CONFIG.whitelist.has(author)) {
                    state.seenKeys.add(postKey);
                    state.skipped += 1;
                    emit("SKIPPED_WHITELIST", author, "Beyaz listede olduğu için gönderi atlandı.");
                    article.scrollIntoView({ behavior: "smooth", block: "center" });
                    setTimeout(() => window.scrollBy({ top: Math.max(320, rect.height * 0.7), behavior: "smooth" }), 300);
                    scheduleNext(2200, "Beyaz liste atlandı, sonraki gönderiye geçiliyor…");
                    return;
                  }

                  if (likeBtn) {
                    article.scrollIntoView({ behavior: "smooth", block: "center" });
                    setTimeout(() => {
                      if (!state.running || state.paused) return;
                      triggerLikeClick(likeBtn, "FEED", author, postKey, () => {
                        setTimeout(() => window.scrollBy({ top: Math.max(420, rect.height * 0.65), behavior: "smooth" }), 550);
                        scheduleWithBreakCheck("Sonraki gönderi için bekleniyor…");
                      });
                    }, 350);
                    return;
                  }
                }

                window.scrollBy({ top: 750, behavior: "smooth" });
                scheduleNext(3500, "Yeni gönderiler yükleniyor…");
              };

              // ---- STORY AUTO-OPEN + AUTO-LIKE ----
              const openFirstStoryFromHome = () => {
                // Skip "Your story" / "Hikayen" and open the first real user story ring
                const trayButtons = Array.from(document.querySelectorAll('button[aria-label], [role="button"][aria-label], li button, [role="menuitem"]'));
                const isOwnStory = (txt) => {
                  const l = normalize(txt);
                  return l.includes("your story") || l.includes("hikayen") || l.includes("add to") || l.includes("ekle");
                };
                for (const btn of trayButtons) {
                  if (!isVisible(btn)) continue;
                  const r = btn.getBoundingClientRect();
                  if (r.top < 20 || r.top > 320 || r.width < 44 || r.height < 44) continue;
                  const aria = normalize(btn.getAttribute("aria-label") || "");
                  const text = normalize(btn.innerText || "");
                  const hasAvatar = !!btn.querySelector("img");
                  if ((aria.includes("story") || aria.includes("hikaye")) && !isOwnStory(aria) && !isOwnStory(text)) {
                    activateElement(btn, true);
                    return true;
                  }
                  if (hasAvatar && r.width <= 120 && r.height <= 140 && !isOwnStory(aria) && !isOwnStory(text) && !btn.closest("article")) {
                    // Confirm this button sits inside a horizontal story bar
                    const parent = btn.closest('ul, [role="menu"], [style*="overflow"]');
                    if (parent && parent.getBoundingClientRect().top < 260) {
                      const allBtns = Array.from(parent.querySelectorAll('button, [role="button"]')).filter(isVisible);
                      if (allBtns.length >= 2 && btn !== allBtns[0]) {
                        activateElement(btn, true);
                        return true;
                      }
                    }
                  }
                }
                return false;
              };

              const findStoryNextButton = () => {
                const candidates = document.querySelectorAll('svg[aria-label], svg title, button[aria-label], [role="button"][aria-label]');
                for (const node of candidates) {
                  const raw = normalize(node.tagName.toLowerCase() === "title" ? node.textContent : node.getAttribute("aria-label"));
                  if (raw === "next" || raw === "ileri" || raw === "sonraki") {
                    const target = node.tagName.toLowerCase() === "title" ? (node.parentElement || node) : node;
                    const btn = findClickableButton(target);
                    if (btn && isVisible(btn)) return btn;
                  }
                }
                return null;
              };

              const runStoryStep = () => {
                if (!location.pathname.startsWith("/stories/")) {
                  state.storyOpenAttempts += 1;
                  if (state.storyOpenAttempts <= 8) {
                    const opened = openFirstStoryFromHome();
                    if (opened) {
                      scheduleNext(2600, "Hikaye açılıyor…");
                      return;
                    }
                  }
                  emit("INFO", "", "Hikaye bulunamadı. Ana sayfada hikayelerin yüklenmesini bekleyin.");
                  scheduleNext(3500, "Hikayeler aranıyor…");
                  return;
                }

                state.storyOpenAttempts = 0;
                const author = getStoryAuthor();
                const storyKey = getStorySlideKey();
                const nextBtn = findStoryNextButton();

                if (state.seenKeys.has(storyKey)) {
                  if (nextBtn) {
                    activateElement(nextBtn, false);
                    scheduleNext(2500, "Sonraki hikayeye geçiliyor…");
                  } else {
                    if (CONFIG.mode === "COMBO_STORIES") {
                      emit("COMBO_NEXT_FEED", "", "Hikayeler bitti, gönderilere geçiliyor…");
                      stop(true);
                      return;
                    }
                    emit("INFO", "", "Görüntülenecek başka hikaye kalmadı (" + state.likes + " beğeni).");
                    stop(true);
                  }
                  return;
                }

                if (CONFIG.skipWhitelisted && author && CONFIG.whitelist.has(author)) {
                  state.seenKeys.add(storyKey);
                  state.skipped += 1;
                  emit("SKIPPED_WHITELIST", author, "Beyaz listede olduğu için hikaye atlandı.");
                  if (nextBtn) activateElement(nextBtn, false);
                  scheduleNext(2200, "Beyaz liste atlandı, sonraki hikayeye geçiliyor…");
                  return;
                }

                const { likeBtn, unlikeBtn } = findLikeControlInRoot(document);
                if (unlikeBtn && !likeBtn) {
                  state.seenKeys.add(storyKey);
                  if (nextBtn) activateElement(nextBtn, false);
                  scheduleNext(2500, "Bu hikaye zaten beğenilmiş, ilerleniyor…");
                  return;
                }

                if (likeBtn) {
                  triggerLikeClick(likeBtn, "STORIES", author, storyKey, () => {
                    setTimeout(() => {
                      if (state.running && !state.paused && nextBtn) {
                        activateElement(nextBtn, false);
                      }
                    }, 850);
                    scheduleWithBreakCheck("Sonraki hikaye için bekleniyor…");
                  });
                } else {
                  scheduleNext(3000, "Hikaye beğenme düğmesi aranıyor…");
                }
              };

              // ---- PROFILE AUTO-FOLLOW (FOLLOWERS / FOLLOWING) ----
              const isFollowButtonText = (raw) => {
                const t = normalize(raw);
                return t === "follow" || t === "takip et";
              };

              const isAlreadyFollowedText = (raw) => {
                const t = normalize(raw);
                return t === "following" || t === "takip ediliyor" || t === "requested" || t === "istek gönderildi" || t === "istek gonderildi" || t === "takip";
              };

              const getFollowDialog = () => {
                const dialogs = Array.from(document.querySelectorAll('[role="dialog"]')).filter(isVisible);
                return dialogs.length ? dialogs[dialogs.length - 1] : null;
              };

              const openProfileList = () => {
                const wantFollowing = CONFIG.followTarget === "following";
                const linkSel = wantFollowing ? 'a[href*="/following"]' : 'a[href*="/followers"]';
                const anchor = Array.from(document.querySelectorAll(linkSel)).find(isVisible);
                if (anchor) {
                  activateElement(anchor, true);
                  return true;
                }
                // Mobile web sometimes renders followers/following as <button> or <div>
                const clickables = Array.from(document.querySelectorAll('button, [role="button"], a')).filter(isVisible);
                for (const el of clickables) {
                  const txt = normalize(el.innerText || el.getAttribute("aria-label") || "");
                  if (wantFollowing) {
                    if ((txt.includes("takip") && !txt.includes("takipçi") && !txt.includes("takipci") && !txt.includes("takip et")) || txt.includes("following")) {
                      activateElement(el, true);
                      return true;
                    }
                  } else {
                    if (txt.includes("takipçi") || txt.includes("takipci") || txt.includes("followers")) {
                      activateElement(el, true);
                      return true;
                    }
                  }
                }
                return false;
              };

              const findRowUsername = (btn) => {
                let row = btn.parentElement;
                const reserved = new Set(["explore", "reels", "stories", "direct", "accounts", "p", "reel", "followers", "following"]);
                for (let i = 0; i < 6 && row; i++) {
                  const anchors = row.querySelectorAll('a[href^="/"]');
                  for (const a of anchors) {
                    const href = a.getAttribute("href") || "";
                    const m = /^\/([A-Za-z0-9._]{1,30})\/?$/.exec(href.split("?")[0]);
                    if (m && !reserved.has(m[1].toLowerCase())) {
                      return m[1].toLowerCase();
                    }
                  }
                  row = row.parentElement;
                }
                return "";
              };

              const findScrollableContainer = (scope) => {
                if (!scope) return null;
                const divs = Array.from(scope.querySelectorAll("div"));
                for (const d of divs) {
                  const cs = window.getComputedStyle(d);
                  if ((cs.overflowY === "auto" || cs.overflowY === "scroll") && d.scrollHeight > d.clientHeight + 20) {
                    return d;
                  }
                }
                return scope;
              };

              const runProfileFollowStep = () => {
                const dialog = getFollowDialog();
                const inListPage = location.pathname.includes("/followers") || location.pathname.includes("/following");

                if (!dialog && !inListPage) {
                  state.listOpenAttempts += 1;
                  if (state.listOpenAttempts <= 6) {
                    const opened = openProfileList();
                    if (opened) {
                      scheduleNext(2600, (CONFIG.followTarget === "following" ? "Takip edilenler" : "Takipçiler") + " listesi açılıyor…");
                      return;
                    }
                  }
                  emit("ERROR", "", "Profildeki takipçi/takip edilenler listesi bulunamadı. X kişinin profilini açıp tekrar deneyin.");
                  stop(true);
                  return;
                }

                const scope = dialog || document.querySelector("main") || document.body;
                const buttons = Array.from(scope.querySelectorAll('button, [role="button"]')).filter(isVisible);

                for (const btn of buttons) {
                  const btnText = normalize(btn.innerText || btn.textContent || "");
                  if (!isFollowButtonText(btnText)) continue;

                  const username = findRowUsername(btn);
                  const rowKey = username || ("btn_" + Math.round(btn.getBoundingClientRect().top));
                  if (state.seenKeys.has(rowKey)) continue;

                  if (CONFIG.skipWhitelisted && username && CONFIG.whitelist.has(username)) {
                    state.seenKeys.add(rowKey);
                    state.skipped += 1;
                    emit("SKIPPED_WHITELIST", username, "Beyaz listede olduğu için takip atlandı.");
                    scheduleNext(1500, "Beyaz liste atlandı…");
                    return;
                  }

                  btn.scrollIntoView({ behavior: "smooth", block: "center" });
                  state.scrollIdleCount = 0;

                  setTimeout(() => {
                    if (!state.running || state.paused) return;
                    let attempt = 0;
                    const checkFollow = () => {
                      if (!state.running) return;
                      attempt += 1;
                      const afterTxt = normalize(btn.innerText || btn.textContent || "");
                      const confirmed = !btn.isConnected || isAlreadyFollowedText(afterTxt);
                      if (confirmed) {
                        state.seenKeys.add(rowKey);
                        state.follows += 1;
                        emit("FOLLOW", username || "kullanici", "Takip edildi (" + state.follows + "/" + CONFIG.sessionLimit + ").");
                        if (state.follows >= CONFIG.sessionLimit) {
                          emit("LIMIT_REACHED", "", "Takip limitine ulaşıldı (" + state.follows + " takip).");
                          stop(true);
                          return;
                        }
                        scheduleWithBreakCheck("Sonraki hesap için bekleniyor…");
                        return;
                      }
                      if (attempt === 1) {
                        try { activateElement(btn, true); } catch (_) {}
                        state.verifyTimer = setTimeout(checkFollow, 500);
                      } else {
                        state.seenKeys.add(rowKey);
                        emit("INFO", username || "", "Takip doğrulanamadı, sıradakine geçiliyor…");
                        scheduleNext(2600, "Sonraki hesap aranıyor…");
                      }
                    };
                    try { activateElement(btn, false); } catch (_) {}
                    state.verifyTimer = setTimeout(checkFollow, 420);
                  }, 250);
                  return;
                }

                // No visible "Takip Et" button right now -> scroll down the list
                state.scrollIdleCount += 1;
                if (state.scrollIdleCount > 8) {
                  emit("INFO", "", "Listede takip edilecek yeni hesap kalmadı (" + state.follows + " takip).");
                  stop(true);
                  return;
                }
                const scroller = findScrollableContainer(scope);
                if (scroller && scroller !== document.body) {
                  scroller.scrollTop += 480;
                } else {
                  window.scrollBy({ top: 520, behavior: "smooth" });
                }
                scheduleNext(2600, "Liste aşağı kaydırılıyor…");
              };

              const step = () => {
                if (!state.running || state.paused) return;
                if (checkBlocked()) return;
                if (currentDoneCount() >= CONFIG.sessionLimit) {
                  emit("LIMIT_REACHED", "", "Oturum veya günlük limite ulaşıldı.");
                  stop(true);
                  return;
                }
                if (CONFIG.mode === "STORIES" || CONFIG.mode === "COMBO_STORIES") {
                  runStoryStep();
                } else if (CONFIG.mode === "PROFILE_FOLLOW") {
                  runProfileFollowStep();
                } else {
                  runFeedStep();
                }
              };

              window.__taAuto = {
                stop,
                getStats: () => ({
                  running: state.running,
                  paused: state.paused,
                  likes: state.likes,
                  feedLikes: state.feedLikes,
                  storyLikes: state.storyLikes,
                  follows: state.follows,
                  skipped: state.skipped
                }),
                pause: () => {
                  state.paused = true;
                  clearTimers();
                  emit("INFO", "", "Otomasyon duraklatıldı.");
                },
                resume: () => {
                  if (!state.running) return;
                  state.paused = false;
                  emit("INFO", "", "Otomasyon devam ediyor…");
                  step();
                }
              };

              if (CONFIG.sessionLimit <= 0) {
                emit("LIMIT_REACHED", "", "Günlük limite zaten ulaşıldı.");
                stop(true);
                return;
              }

              const startMsg = CONFIG.mode === "STORIES"
                ? "Hikaye beğenme başlatıldı."
                : CONFIG.mode === "COMBO_STORIES"
                  ? "Kombine mod başlatıldı (1/2: Hikayeler)."
                  : CONFIG.mode === "PROFILE_FOLLOW"
                    ? "Profil otomatik takip başlatıldı."
                    : "Ana sayfa beğenme başlatıldı.";
              emit("INFO", "", startMsg);
              step();
            })();
        """.trimIndent()
    }

    fun buildCustomAutomationWrapperJs(
        settings: AutomationSettings,
        dailyActionsUsed: Int,
        whitelist: Set<String>,
        customJs: String
    ): String {
        val wlArray = JSONArray()
        if (settings.skipWhitelisted) {
            whitelist.forEach { wlArray.put(it.trim().removePrefix("@").lowercase(Locale.ROOT)) }
        }
        val modeStr = settings.mode.name
        val remainingDaily = (settings.dailyLimit - dailyActionsUsed).coerceAtLeast(0)
        val effectiveSessionCap = minOf(settings.sessionLimit, remainingDaily)
        val configJson = """
            {
              "mode": "$modeStr",
              "followTarget": "${settings.followTarget.name}",
              "targetUsername": "${settings.targetUsername.trim().removePrefix("@").lowercase(Locale.ROOT)}",
              "sessionLimit": $effectiveSessionCap,
              "dailyLimit": ${settings.dailyLimit},
              "dailyUsed": $dailyActionsUsed,
              "minDelaySec": ${settings.minDelaySec.coerceAtLeast(3)},
              "maxDelaySec": ${settings.maxDelaySec.coerceAtLeast(settings.minDelaySec.coerceAtLeast(3))},
              "autoBreakEnabled": ${settings.autoBreakEnabled},
              "breakEveryN": ${settings.breakEveryN.coerceIn(2, 50)},
              "breakDurationSec": ${settings.breakDurationSec.coerceIn(10, 180)},
              "skipWhitelisted": ${settings.skipWhitelisted},
              "whitelist": $wlArray
            }
        """.trimIndent()
        return """
            (() => {
              try {
                if (location.hostname !== "www.instagram.com") return;
                window.__TA_CONFIG = $configJson;
                if (window.__taAuto && typeof window.__taAuto.stop === "function") {
                  window.__taAuto.stop(true);
                }
              } catch (_) {}
            })();
            try {
              $customJs
            } catch (e) {
              try {
                window.TakipAnalizBridge?.onAutomationEvent(JSON.stringify({
                  type: "ERROR",
                  username: "",
                  detail: "Özel otomasyon JS hatası: " + (e?.message || e)
                }));
              } catch (_) {}
            }
        """.trimIndent()
    }

    const val PAUSE_JS = "try { window.__taAuto?.pause(); } catch (_) {}"
    const val RESUME_JS = "try { window.__taAuto?.resume(); } catch (_) {}"
    const val STOP_JS = "try { window.__taAuto?.stop(false); } catch (_) {}"
}
