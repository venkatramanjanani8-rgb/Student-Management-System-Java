/**
 * Client-side interactivity for the CODTECH Student Management System.
 * Handles mobile sidebar drawer, delete confirmation modal, dismissible alerts,
 * and the offline SVG donut chart on the dashboard.
 */
document.addEventListener("DOMContentLoaded", () => {
  initSidebarToggle();
  initDismissibleAlerts();
  initDeleteModal();
  initStatusDonutChart();
});

function initSidebarToggle() {
  const toggleBtn = document.getElementById("menuToggleBtn");
  const sidebar = document.getElementById("appSidebar");
  const overlay = document.getElementById("sidebarOverlay");

  if (!toggleBtn || !sidebar || !overlay) return;

  const closeSidebar = () => {
    sidebar.classList.remove("open");
    overlay.classList.remove("open");
  };

  toggleBtn.addEventListener("click", () => {
    sidebar.classList.toggle("open");
    overlay.classList.toggle("open");
  });

  overlay.addEventListener("click", closeSidebar);
}

function initDismissibleAlerts() {
  document.querySelectorAll("[data-alert-close]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const alertEl = btn.closest(".alert");
      if (alertEl) alertEl.remove();
    });
  });

  // Automatically dismiss success banners after 6 seconds
  document.querySelectorAll(".alert-success").forEach((el) => {
    window.setTimeout(() => {
      if (el.isConnected) el.remove();
    }, 6000);
  });
}

function initDeleteModal() {
  const modal = document.getElementById("deleteConfirmModal");
  const form = document.getElementById("deleteConfirmForm");
  const studentNameEl = document.getElementById("deleteStudentName");
  const cancelBtn = document.getElementById("cancelDeleteBtn");

  if (!modal || !form) return;

  document.querySelectorAll("[data-delete-url]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const url = btn.getAttribute("data-delete-url");
      const name = btn.getAttribute("data-student-name") || "this student";
      form.setAttribute("action", url);
      if (studentNameEl) studentNameEl.textContent = name;
      modal.classList.add("open");
    });
  });

  const closeModal = () => modal.classList.remove("open");
  if (cancelBtn) cancelBtn.addEventListener("click", closeModal);
  modal.addEventListener("click", (event) => {
    if (event.target === modal) closeModal();
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") closeModal();
  });
}

function initStatusDonutChart() {
  const chartSvg = document.getElementById("statusDonutChart");
  if (!chartSvg) return;

  const active = Number(chartSvg.dataset.active || 0);
  const graduated = Number(chartSvg.dataset.graduated || 0);
  const onHold = Number(chartSvg.dataset.hold || 0);
  const total = active + graduated + onHold;

  const radius = 72;
  const circumference = 2 * Math.PI * radius;
  const segments = [
    { value: active, color: "#16a34a", label: "Active" },
    { value: graduated, color: "#2563eb", label: "Graduated" },
    { value: onHold, color: "#ea580c", label: "On Hold" }
  ];

  // Reset previously drawn circles
  while (chartSvg.firstChild) {
    chartSvg.removeChild(chartSvg.firstChild);
  }

  const ns = "http://www.w3.org/2000/svg";

  // Background track ring
  const track = document.createElementNS(ns, "circle");
  track.setAttribute("cx", "95");
  track.setAttribute("cy", "95");
  track.setAttribute("r", String(radius));
  track.setAttribute("fill", "none");
  track.setAttribute("stroke", "#eef2f7");
  track.setAttribute("stroke-width", "20");
  chartSvg.appendChild(track);

  if (total === 0) return;

  let offset = 0;
  segments.forEach((seg) => {
    if (seg.value <= 0) return;
    const segmentLength = (seg.value / total) * circumference;
    const circle = document.createElementNS(ns, "circle");
    circle.setAttribute("cx", "95");
    circle.setAttribute("cy", "95");
    circle.setAttribute("r", String(radius));
    circle.setAttribute("fill", "none");
    circle.setAttribute("stroke", seg.color);
    circle.setAttribute("stroke-width", "20");
    circle.setAttribute("stroke-dasharray", `${segmentLength} ${circumference}`);
    circle.setAttribute("stroke-dashoffset", String(-offset));
    circle.setAttribute("transform", "rotate(-90 95 95)");

    const title = document.createElementNS(ns, "title");
    title.textContent = `${seg.label}: ${seg.value} (${((seg.value / total) * 100).toFixed(1)}%)`;
    circle.appendChild(title);

    chartSvg.appendChild(circle);
    offset += segmentLength;
  });
}
