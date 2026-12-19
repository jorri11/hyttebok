const siteId = document.currentScript.getAttribute("data-site-id");
const path = document.location.pathname;
const referrer = document.referrer;
const origin = new URL(document.currentScript.src).origin;

fetch(`${origin}/event`, {
  method: "POST",
  body: JSON.stringify({
    siteId,
    path,
    referrer,
  }),
  headers: {
    "Content-Type": "application/json",
  },
}).catch((error) => {
  console.error(
    "Seems like something is wrong with the tracking script from hyttebok",
    error,
  );
});
