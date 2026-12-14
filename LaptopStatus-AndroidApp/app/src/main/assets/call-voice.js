(() => {
  const isAndroid = !!(window.Android && typeof window.Android.remoteCall === 'function');
  const side = isAndroid ? 'android' : 'windows';
  let peer = null, localStream = null, callId = '', lastRevision = -1, sentOffer = false, handledSignal = '', ringContext = null, ringTimer = 0, ringOsc = null, callStartedAt = 0, liveCallPayload = {}, callUiError = '', callAudioError = '';
  const parse = value => { try { return typeof value === 'string' ? JSON.parse(value) : value || {}; } catch (_) { return {}; } };
  function setStatus(text) { const e = document.querySelector('#callStatus'); if (e) e.textContent = text; }
  function ensureCallOverlay() {
    let overlay = document.querySelector('#callOverlay');
    if (overlay) return overlay;
    overlay = document.createElement('section'); overlay.id = 'callOverlay'; overlay.className = 'ls-call-overlay'; overlay.hidden = true;
    overlay.setAttribute('role', 'dialog'); overlay.setAttribute('aria-modal', 'true'); overlay.setAttribute('aria-label', 'Panggilan suara');
    overlay.innerHTML = '<div class="call"><div class="av" id="callAvatar"><span id="callInitial">L</span><span class="badge" aria-hidden="true">☎</span></div><h2 id="callPeerName">Laptop</h2><p class="d" id="callStatus">Memanggil…</p><div class="wave" id="callWave" aria-hidden="true" hidden><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i><i></i></div><small id="callTimer" hidden></small><div class="cd" id="callDial" hidden><svg width="160" height="160" viewBox="0 0 110 110"><circle cx="55" cy="55" r="50"/><circle class="v" id="callDialProgress" cx="55" cy="55" r="50"/></svg><b id="callDialNumber">10</b></div><p id="callCountdown" hidden></p><small id="callCancelHint" hidden>Pembatalan memerlukan kata sandi Windows.</small><input class="cancel-password" id="callCancelPassword" type="password" autocomplete="current-password" placeholder="Kata sandi untuk membatalkan" aria-label="Kata sandi untuk membatalkan shutdown" hidden><small class="call-error" id="callError" role="alert"></small><div class="row"><button class="go" id="callAnswer" type="button" hidden>Angkat</button><button class="no" id="callEnd" type="button">Batalkan</button><button class="sic" id="callSicnorp" type="button" hidden>SICNORP</button><button id="callCancelSicnorp" type="button" hidden>Batalkan shutdown</button><button id="callDismiss" type="button" hidden>Tutup</button></div></div>';
    document.body.append(overlay);
    return overlay;
  }
  function renderCallOverlay(d) {
    liveCallPayload = d || liveCallPayload;
    const overlay = ensureCallOverlay(), state = d.callState || 'idle', caller = d.callCaller || '';
    const due = Number(d.sicnorpDueEpochMs) || 0, seconds = due > Date.now() ? Math.ceil((due - Date.now()) / 1000) : 0;
    const active = state === 'active', ringing = state === 'ringing', incoming = ringing && caller === (side === 'android' ? 'windows' : 'android'), countdownActive = seconds > 0;
    if (state !== 'idle') callUiError = '';
    overlay.hidden = !(active || ringing || countdownActive || callUiError);
    const screen = overlay.querySelector('.call');
    screen.classList.toggle('hot', countdownActive);
    overlay.dataset.state = countdownActive ? 'countdown' : state;
    const peerName = isAndroid ? (d.deviceName || 'Laptop') : (caller === 'android' ? 'Ponsel Android' : 'Android');
    overlay.querySelector('#callPeerName').textContent = callUiError ? 'Panggilan tidak dapat dimulai' : countdownActive ? 'SICNORP aktif' : peerName;
    overlay.querySelector('#callInitial').textContent = (peerName.trim()[0] || '?').toUpperCase();
    overlay.querySelector('#callAvatar').classList.toggle('ring', ringing && !countdownActive);
    const status = overlay.querySelector('#callStatus');
    status.hidden = countdownActive;
    status.textContent = callUiError || callAudioError || (countdownActive ? 'SICNORP sedang berjalan' : active ? 'Panggilan tersambung' : incoming ? 'Panggilan masuk' : 'Memanggil…');
    const wave = overlay.querySelector('#callWave'); wave.hidden = !active || countdownActive;
    const timer = overlay.querySelector('#callTimer');
    timer.hidden = !active || countdownActive;
    if (active) { if (!callStartedAt) callStartedAt = Date.now(); const elapsed = Math.max(0, Math.floor((Date.now() - callStartedAt) / 1000)); timer.textContent = `${String(elapsed / 60 | 0).padStart(2, '0')}:${String(elapsed % 60).padStart(2, '0')}`; }
    else callStartedAt = 0;
    const dial = overlay.querySelector('#callDial'); dial.hidden = !countdownActive;
    const dialNumber = overlay.querySelector('#callDialNumber');
    if (dialNumber.textContent !== String(seconds)) {
      dialNumber.textContent = String(seconds);
      dialNumber.classList.remove('tick'); void dialNumber.offsetWidth; dialNumber.classList.add('tick');
    }
    overlay.querySelector('#callDialProgress').style.strokeDashoffset = String(314 * (1 - Math.min(seconds, 10) / 10));
    const countdown = overlay.querySelector('#callCountdown'); countdown.hidden = !countdownActive;
    countdown.textContent = countdownActive ? `Laptop akan dimatikan dalam ${seconds} detik.` : '';
    const cancelHint = overlay.querySelector('#callCancelHint'); cancelHint.hidden = !countdownActive;
    const answer = overlay.querySelector('#callAnswer'); answer.hidden = !incoming || countdownActive;
    const end = overlay.querySelector('#callEnd'); end.hidden = !!callUiError || countdownActive || !(active || ringing); end.textContent = incoming ? 'Tolak' : ringing ? 'Batalkan' : 'Akhiri';
    answer.textContent = 'Angkat';
    const sic = overlay.querySelector('#callSicnorp'); sic.hidden = !!callUiError || !active || countdownActive;
    overlay.querySelector('#callCancelSicnorp').hidden = !countdownActive;
    overlay.querySelector('#callCancelPassword').hidden = !countdownActive || isAndroid;
    overlay.querySelector('#callError').textContent = '';
    overlay.querySelector('#callDismiss').hidden = !callUiError;
    const launcher = document.querySelector('#callStart'); if (launcher) launcher.hidden = active || ringing;
  }  function startRing() {
    if (ringTimer) return;
    try {
      const AudioContext = window.AudioContext || window.webkitAudioContext;
      if (!AudioContext) return;
      ringContext = ringContext || new AudioContext(); ringContext.resume().catch(() => {});
      let pulse = 0;
      const tick = () => {
        if (!ringContext || ringContext.state !== 'running') return;
        if (pulse++ % 12 < 3) {
          ringOsc = ringContext.createOscillator(); const gain = ringContext.createGain();
          ringOsc.type = 'sine'; ringOsc.frequency.value = 440; gain.gain.value = 0.045;
          ringOsc.connect(gain); gain.connect(ringContext.destination); ringOsc.start(); ringOsc.stop(ringContext.currentTime + 0.24);
          ringOsc.onended = () => { ringOsc?.disconnect(); gain.disconnect(); };
        }
      };
      tick(); ringTimer = window.setInterval(tick, 250);
    } catch (_) { /* Android background calls use the system ringtone notification. */ }
  }
  function stopRing() { if (ringTimer) window.clearInterval(ringTimer); ringTimer = 0; try { ringOsc?.stop(); } catch (_) {} ringOsc = null; }
  function sendSignal(signal) {
    const body = JSON.stringify({ ...signal, from: side, callId });
    if (isAndroid) window.Android.remoteCall('signal', body);
    else if (typeof window.send === 'function') window.send('call:signal', { signal: JSON.parse(body) });
  }
  async function media() {
    if (peer) return peer;
    if (!navigator.mediaDevices?.getUserMedia || !window.RTCPeerConnection) throw new Error('Panggilan suara memerlukan WebRTC dan izin mikrofon pada perangkat ini.');
    localStream = await navigator.mediaDevices.getUserMedia({ audio: { echoCancellation: true, noiseSuppression: true, autoGainControl: true }, video: false });
    if (isAndroid) window.Android.setCallForeground(true);
    peer = new RTCPeerConnection({ iceServers: [{ urls: ['stun:stun.l.google.com:19302'] }], iceCandidatePoolSize: 4 });
    localStream.getTracks().forEach(track => peer.addTrack(track, localStream));
    peer.ontrack = event => {
      let audio = document.querySelector('#laptopStatusRemoteCallAudio');
      if (!audio) { audio = document.createElement('audio'); audio.id = 'laptopStatusRemoteCallAudio'; audio.autoplay = true; audio.playsInline = true; audio.muted = false; audio.volume = 1; audio.setAttribute('playsinline', ''); audio.style.cssText = 'position:fixed;width:1px;height:1px;opacity:0;pointer-events:none;left:-10px;bottom:-10px'; document.body.append(audio); }
      audio.srcObject = event.streams?.[0] || new MediaStream([event.track]);
      audio.play().then(() => { callAudioError = ''; setStatus('Panggilan tersambung · audio aktif.'); }).catch(error => {
        callAudioError = error?.name === 'NotAllowedError' ? 'Audio diblokir. Ketuk Angkat sekali lagi atau periksa izin suara perangkat.' : 'Audio lawan bicara tidak dapat diputar. Periksa volume dan perangkat keluaran.';
        setStatus(callAudioError);
      });
    };
    peer.oniceconnectionstatechange = () => { if (peer && ['failed', 'disconnected'].includes(peer.iceConnectionState)) setStatus('Jaringan panggilan terputus. Periksa Wi‑Fi atau Tailscale.'); };
    peer.onconnectionstatechange = () => setStatus(peer?.connectionState === 'connected' ? 'Panggilan tersambung.' : `Panggilan: ${peer?.connectionState || 'menghubungkan'}.`);
    return peer;
  }
  function waitIce(pc) {
    if (pc.iceGatheringState === 'complete') return Promise.resolve();
    return new Promise(resolve => {
      const done = () => { if (pc.iceGatheringState === 'complete') { pc.removeEventListener('icegatheringstatechange', done); resolve(); } };
      // Bound call setup latency when STUN gathering stalls. LAN candidates are
      // available early; waiting the old 9 seconds delayed first audio noticeably.
      pc.addEventListener('icegatheringstatechange', done); setTimeout(() => { pc.removeEventListener('icegatheringstatechange', done); resolve(); }, 2500);
    });
  }
  async function createOffer() {
    const pc = await media(); const offer = await pc.createOffer(); await pc.setLocalDescription(offer); await waitIce(pc);
    sendSignal({ kind: 'offer', sdp: pc.localDescription.sdp }); sentOffer = true; setStatus('Memanggil…');
  }
  async function handleState(data) {
    const d = parse(data), state = d.callState || 'idle', id = d.callId || '';
    window.laptopStatusSicnorpDueEpochMs = Number(d.sicnorpDueEpochMs) || 0;
    if (id && callId && id !== callId) closeCall();
    if (id) callId = id;
    if (Number.isFinite(Number(d.callRevision)) && Number(d.callRevision) === lastRevision) return;
    if (Number.isFinite(Number(d.callRevision))) lastRevision = Number(d.callRevision);
    if (state === 'idle' || !id) { closeCall(); setStatus('Belum ada panggilan aktif.'); renderCallOverlay(d); return; }
    renderCallOverlay(d);
    if (state === 'ringing') {
      const waitingForAnswer = d.callCaller === side;
      setStatus(waitingForAnswer ? 'Memanggil…' : 'Panggilan masuk.');
      if (isAndroid) stopRing(); // Native ringtone service avoids WebAudio autoplay/mute delays.
      else if (incoming) stopRing(); else if (waitingForAnswer) startRing(); else stopRing();
    } else stopRing();
    if (state !== 'active') return;
    const remote = parse(d.callSignal);
    if (d.callCaller === side && !sentOffer && !remote.kind) { await createOffer(); return; }
    if (!remote.kind || remote.from === side || remote.callId && remote.callId !== callId) return;
    const signalKey = `${remote.callId}:${remote.kind}:${remote.sdp || ''}`;
    if (signalKey === handledSignal) return;
    handledSignal = signalKey;
    try {
      const pc = await media();
      if (remote.kind === 'offer' && !pc.remoteDescription) {
        await pc.setRemoteDescription({ type: 'offer', sdp: remote.sdp });
        const answer = await pc.createAnswer(); await pc.setLocalDescription(answer); await waitIce(pc);
        sendSignal({ kind: 'answer', sdp: pc.localDescription.sdp });
      } else if (remote.kind === 'answer' && pc.localDescription?.type === 'offer' && !pc.remoteDescription) {
        await pc.setRemoteDescription({ type: 'answer', sdp: remote.sdp });
      }
    } catch (error) { setStatus(error?.message || 'Panggilan suara gagal dimulai.'); }
  }
  function closeCall() {
    stopRing();
    if (peer) { try { peer.close(); } catch (_) {} }
    peer = null; sentOffer = false; handledSignal = ''; callId = ''; callAudioError = '';
    if (localStream) localStream.getTracks().forEach(track => track.stop());
    if (isAndroid && window.Android?.setCallForeground) window.Android.setCallForeground(false);
    localStream = null;
    const audio = document.querySelector('#laptopStatusRemoteCallAudio'); if (audio) { audio.pause(); audio.srcObject = null; audio.remove(); }
  }
  async function actionForButton(id) {
    try {
      if (id === 'callStart' || id === 'callAnswer') await media();
      if (id === 'callStart') {
        if (isAndroid) window.Android.remoteCall('invite', '');
        else if (typeof window.send === 'function') window.send('call:start', {});
      } else if (id === 'callAnswer') {
        if (isAndroid) window.Android.remoteCall('accept', '');
        else if (typeof window.send === 'function') window.send('call:answer', {});
      } else if (id === 'callEnd') {
        if (isAndroid) window.Android.remoteCall('end', '');
        else if (typeof window.send === 'function') window.send('call:end', {});
        closeCall();
      }
    } catch (error) {
      callUiError = !isAndroid && ['NotAllowedError', 'PermissionDeniedError'].includes(error?.name)
        ? 'Akses mikrofon Windows ditolak. Aktifkan Pengaturan > Privasi & keamanan > Mikrofon dan Akses mikrofon untuk aplikasi desktop, lalu coba lagi.'
        : error?.message || 'Izin mikrofon diperlukan untuk melakukan panggilan.';
      renderCallOverlay({ ...liveCallPayload, callState: 'idle' });
      const status = document.querySelector('#callStatus'); if (status) { status.hidden = false; status.textContent = callUiError; }
      const title = document.querySelector('#callPeerName'); if (title) title.textContent = 'Panggilan tidak dapat dimulai';
      const overlay = document.querySelector('#callOverlay'); if (overlay) overlay.hidden = false;
    }
  }
  document.addEventListener('click', event => {
    const button = event.target?.closest?.('button');
    if (!button || !['callStart', 'callAnswer', 'callEnd', 'callSicnorp', 'callCancelSicnorp', 'callDismiss'].includes(button.id)) return;
    event.preventDefault(); event.stopImmediatePropagation();
    if (button.id === 'callDismiss') { callUiError = ''; const overlay = document.querySelector('#callOverlay'); if (overlay) overlay.hidden = true; return; }
    if (button.id === 'callSicnorp' || button.id === 'callCancelSicnorp') {
      const action = button.id === 'callSicnorp' ? 'sicnorp' : 'cancel-sicnorp';
      const payload = action === 'cancel-sicnorp' && !isAndroid ? JSON.stringify({ password: document.querySelector('#callCancelPassword')?.value || '' }) : '';
      if (isAndroid) window.Android.remoteCall(action, payload);
      else if (typeof window.send === 'function') window.send(action === 'sicnorp' ? 'call:sicnorp' : 'call:cancel-sicnorp', payload ? JSON.parse(payload) : {});
      return;
    }
    actionForButton(button.id);
  }, true);
  window.LaptopStatusCall = { prepare: media, accept: async () => { await media(); if (isAndroid) window.Android.remoteCall('accept', ''); else window.send?.('call:answer', {}); }, close: closeCall };
  setInterval(() => {
    const activeTimer = document.querySelector('#callTimer');
    if (activeTimer && !activeTimer.hidden && callStartedAt) {
      const elapsed = Math.max(0, Math.floor((Date.now() - callStartedAt) / 1000));
      activeTimer.textContent = `${String(elapsed / 60 | 0).padStart(2, '0')}:${String(elapsed % 60).padStart(2, '0')}`;
    }
    const dueCountdown = Number(liveCallPayload.sicnorpDueEpochMs) || 0;
    if (dueCountdown > Date.now()) {
      const seconds = Math.ceil((dueCountdown - Date.now()) / 1000), countdown = document.querySelector('#callCountdown');
      if (countdown) { countdown.hidden = false; countdown.textContent = `Laptop akan dimatikan dalam ${seconds} detik.`; }
      const dial = document.querySelector('#callDialNumber'); if (dial) dial.textContent = String(seconds);
      const progress = document.querySelector('#callDialProgress'); if (progress) progress.style.strokeDashoffset = String(314 * (1 - Math.min(seconds, 10) / 10));
      const sic = document.querySelector('#callSicnorp'); if (sic) sic.hidden = true;
      const cancel = document.querySelector('#callCancelSicnorp'); if (cancel) cancel.hidden = false;
      const password = document.querySelector('#callCancelPassword'); if (password) password.hidden = isAndroid;
    }
    const due = Number(window.laptopStatusSicnorpDueEpochMs) || 0;
    const seconds = due > Date.now() ? Math.ceil((due - Date.now()) / 1000) : 0;
    const label = document.querySelector('#sicnorpStatus');
    if (label) label.textContent = seconds > 0 ? ` SICNORP: laptop mati dalam ${seconds} detik.` : '';
    const dial = document.querySelector('#callDialNumber');
    if (dial && seconds > 0 && dial.textContent !== String(seconds)) {
      dial.textContent = String(seconds); dial.classList.remove('tick'); void dial.offsetWidth; dial.classList.add('tick');
    }
    const windowsLabel = document.querySelector('#callStatus');
    if (windowsLabel && seconds > 0 && !isAndroid) windowsLabel.textContent = `SICNORP: laptop mati dalam ${seconds} detik.`;
  }, 1000);
  if (window.LaptopStatus?.updateStatus) {
    const original = window.LaptopStatus.updateStatus;
    window.LaptopStatus.updateStatus = function (value) { const result = original.apply(this, arguments); handleState(value); return result; };
  }
  if (typeof window.laptopStatusSetState === 'function') {
    const original = window.laptopStatusSetState;
    window.laptopStatusSetState = function (value) { const result = original.apply(this, arguments); handleState(value); return result; };
  }
})();
