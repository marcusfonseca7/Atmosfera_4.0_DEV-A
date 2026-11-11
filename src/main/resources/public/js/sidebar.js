const sidebar_btn = document.getElementById("sidebar_btn");
const sidebar = document.getElementById("sidebar");
const dashboard_section = document.getElementById("dashboard_section");

sidebar_btn.addEventListener("click", () =>{
    sidebar.classList.toggle("closed");
    dashboard_section.classList.toggle("opened");
});