document.addEventListener('DOMContentLoaded', function () {
    // 삭제 버튼 클릭 시 확인창 표시
    document.querySelectorAll('form.todo-delete-form').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            const confirmed = confirm('정말 삭제하시겠습니까?');
            if (!confirmed) {
                event.preventDefault();
            }
        });
    });
});
