//document.addEventListener("DOMContentLoaded", () => {
//    const snackbar = document.querySelector(".snackbar");
//    if (snackbar) {
//        snackbar.classList.add("show");
//        setTimeout(() => {
//            snackbar.classList.remove("show");
//        }, 3000);
//    }
//});

document.addEventListener("DOMContentLoaded", () => {
    console.log("JS fired");
    const snackbar = document.querySelector(".snackbar");
    console.log("snackbar element:", snackbar);
    if (snackbar) {
        snackbar.classList.add("show");
        setTimeout(() => {
            snackbar.classList.remove("show");
        }, 3000);
    }
});