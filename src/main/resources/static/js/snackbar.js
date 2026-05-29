document.addEventListener("DOMContentLoaded", () => {
    const snackbars = document.querySelectorAll(".snackbar");

    snackbars.forEach(snackbar => {
        snackbar.classList.add("show");
        setTimeout(() => {
            snackbar.classList.remove("show");
        }, 3000);
    });
});