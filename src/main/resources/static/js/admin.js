// 사이드바 토글 및 메뉴 활성화
(function () {
    // 사이드바 토글
    const toggleBtn = document.getElementById('toggleSidebar');
    const shell = document.querySelector('.admin-shell');
    if (toggleBtn && shell) {
        toggleBtn.addEventListener('click', () => {
            shell.classList.toggle('sidebar-collapsed');
            localStorage.setItem('sidebar-collapsed', shell.classList.contains('sidebar-collapsed'));
        });
        // 초기 상태 복원
        if (localStorage.getItem('sidebar-collapsed') === 'true') {
            shell.classList.add('sidebar-collapsed');
        }
    }

    // 현재 경로 기준으로 메뉴 active 처리
    const path = location.pathname;
    const items = document.querySelectorAll('.sidebar .menu .item');
    items.forEach(a => {
        const href = a.getAttribute('href');
        const isAdminRoot = href === '/admin';
        if ((isAdminRoot && path === '/admin') || (!isAdminRoot && path.startsWith(href))) {
            a.classList.add('active');
        }
    });
})();
