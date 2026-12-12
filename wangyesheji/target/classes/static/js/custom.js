/**
 * 天津理工大学中环信息学院实验室设备资产与借用管理系统
 * 前端交互脚本
 */

document.addEventListener('DOMContentLoaded', function () {
    // 1. 中转页倒计时自动跳转
    const countdownElement = document.getElementById('countdownNumber');
    const countdownProgressBar = document.getElementById('countdownBar');
    const redirectBtn = document.getElementById('redirectNowBtn');

    if (countdownElement && redirectBtn) {
        let totalSeconds = parseInt(countdownElement.innerText, 10) || 3;
        let currentSeconds = totalSeconds;
        const targetUrl = redirectBtn.getAttribute('href');

        const interval = setInterval(function () {
            currentSeconds--;
            if (currentSeconds >= 0) {
                countdownElement.innerText = currentSeconds;
                if (countdownProgressBar) {
                    const percentage = (currentSeconds / totalSeconds) * 100;
                    countdownProgressBar.style.width = percentage + '%';
                }
            }
            if (currentSeconds <= 0) {
                clearInterval(interval);
                window.location.href = targetUrl;
            }
        }, 1000);
    }

    // 2. 移动端侧边栏切换
    const sidebarToggleBtn = document.getElementById('sidebarToggleBtn');
    const appSidebar = document.querySelector('.app-sidebar');
    if (sidebarToggleBtn && appSidebar) {
        sidebarToggleBtn.addEventListener('click', function () {
            appSidebar.classList.toggle('show');
        });
    }

    // 3. 模态框通用回填处理 (借用模态框等)
    const borrowModal = document.getElementById('borrowModal');
    if (borrowModal) {
        borrowModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            if (button) {
                const eqId = button.getAttribute('data-eq-id');
                const eqName = button.getAttribute('data-eq-name');
                const assetCode = button.getAttribute('data-asset-code');
                const modalEqId = borrowModal.querySelector('#modalEqId');
                const modalEqName = borrowModal.querySelector('#modalEqName');
                const modalAssetCode = borrowModal.querySelector('#modalAssetCode');

                if (modalEqId) modalEqId.value = eqId;
                if (modalEqName) modalEqName.innerText = eqName;
                if (modalAssetCode) modalAssetCode.innerText = assetCode;
            }
        });
    }
});
