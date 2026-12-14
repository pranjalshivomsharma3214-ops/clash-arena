(() => {
  // Social Bar ad unit (loads once on the Player Portal).
  const socialBar = document.createElement("script");
  socialBar.src = "https://bauval.org/14/18de47551734b045762c03946eff962c";
  socialBar.setAttribute("data-cfasync", "false");
  document.head.appendChild(socialBar);

  const nativeSlot = document.getElementById("caNativeAd");
  const bannerSlot = document.getElementById("caBannerAd");
  const rectangleSlot = document.getElementById("caRectangleAd");
  if (!nativeSlot || !bannerSlot || !rectangleSlot) return;

  function addScript(src, target, extra = {}) {
    return new Promise(resolve => {
      const script = document.createElement("script");
      script.src = src;
      script.async = true;
      script.setAttribute("data-cfasync", "false");
      Object.entries(extra).forEach(([key, value]) => script.setAttribute(key, value));
      script.onload = resolve;
      script.onerror = resolve;
      target.appendChild(script);
    });
  }

  // Native ad unit
  addScript(
    "https://bauval.org/21/14c3687e0c0eebb58b87bfdfb8081065",
    nativeSlot,
    { fetchpriority: "high" }
  );

  // Load the two atOptions units in sequence because both use the global atOptions object.
  (async () => {
    window.atOptions = {
      key: "ce398e3b1e7729135adb783da21f04ac",
      format: "iframe",
      height: 50,
      width: 320,
      params: {}
    };
    await addScript("https://bauval.org/22/ce398e3b1e7729135adb783da21f04ac", bannerSlot);

    window.atOptions = {
      key: "a4aa2dbfe46f0c4b288f0f087169b535",
      format: "iframe",
      height: 250,
      width: 300,
      params: {}
    };
    await addScript("https://bauval.org/22/a4aa2dbfe46f0c4b288f0f087169b535", rectangleSlot);
  })();
})();