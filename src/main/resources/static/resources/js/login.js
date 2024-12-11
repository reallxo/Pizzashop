window.addEventListener("load", () => {
  window.scrollTo({
    top: document.querySelector("header").offsetHeight,
    behavior: "smooth",
  });
});

document.addEventListener("DOMContentLoaded", () => {
  const passwordField = document.getElementById("password");
  const confirmPasswordField = document.getElementById("confirm_password");
  const confirmPasswordIcon = document.getElementById("confirm-password-icon");

  function updateIcon() {
    if (confirmPasswordField.value === "") {
      confirmPasswordIcon.className = "bx bx-lock-alt"; // Reset to default icon
    } else if (passwordField.value === confirmPasswordField.value) {
      confirmPasswordIcon.className = "bx bxs-lock-open"; // Matching passwords icon
    } else {
      confirmPasswordIcon.className = "bx bxs-lock"; // Non-matching passwords icon
    }
  }

  passwordField.addEventListener("input", updateIcon);
  confirmPasswordField.addEventListener("input", updateIcon);
});
