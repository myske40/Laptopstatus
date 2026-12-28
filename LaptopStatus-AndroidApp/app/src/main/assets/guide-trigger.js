(() => {
  const radar = document.querySelector('.radar');
  if (!radar) return;
  let count = 0, last = 0;
  radar.style.touchAction = 'manipulation';
  radar.addEventListener('click', () => {
    const now = performance.now();
    count = now - last < 600 ? count + 1 : 1;
    last = now;
    if (!matchMedia('(prefers-reduced-motion: reduce)').matches) {
      radar.animate([{transform:'scale(.95)'},{transform:'scale(1)'}], {duration:180, easing:'ease-out'});
    }
    if (count === 3) {
      count = 0;
      if (window.Android && typeof window.Android.openPanduan === 'function') window.Android.openPanduan();
    }
  });
  radar.addEventListener('keydown', e => {
    if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); radar.click(); }
  });
})();
