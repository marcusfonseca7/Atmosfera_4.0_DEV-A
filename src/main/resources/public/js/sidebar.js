const sidebar_btn = document.getElementById("sidebar_btn");
const sidebar = document.getElementById("sidebar");

sidebar_btn.addEventListener("click", () =>{
    sidebar.classList.toggle("closed");
});