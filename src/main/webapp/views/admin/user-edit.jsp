<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/common/taglib.jsp" %>
<c:if test="${empty sessionScope.account || sessionScope.account.roleid != 1}">
    <c:redirect url="/admin/categories" />
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Chỉnh sửa Người dùng - Dashboard Admin</title>
    <style>
        .page-title { color: #ff0000; font-size: 26px; font-weight: 700; margin-top: 0; margin-bottom: 4px; }
        .page-subtitle { color: #666666; font-size: 14px; margin-bottom: 20px; }
        .admin-panel { background: #ffffff; border: 1px solid #e0e0e0; border-radius: 6px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); max-width: 780px; }
        .admin-panel-header { background-color: #f7f7f7; border-bottom: 1px solid #e0e0e0; padding: 14px 20px; font-weight: 600; color: #333333; font-size: 15px; }
        .admin-panel-body { padding: 25px; }
    </style>
</head>
<body>
<div class="mb-3">
    <h1 class="page-title"><i class="fa fa-user-edit text-danger me-2"></i>Chỉnh sửa Người dùng</h1>
    <p class="page-subtitle mb-0">Cập nhật thông tin, phân quyền và trạng thái tài khoản</p>
</div>

<div class="admin-panel">
    <div class="admin-panel-header">
        <i class="fa fa-edit me-1"></i> Tài khoản #${u.id} — <strong>@${u.username}</strong>
    </div>
    <div class="admin-panel-body">
        <c:if test="${not empty error}">
            <div class="alert alert-danger py-2 mb-3"><i class="fa fa-exclamation-triangle me-1"></i> ${error}</div>
        </c:if>

        <form action="${ctx}/admin/users/update" method="post" enctype="multipart/form-data">
            <input type="hidden" name="id" value="${u.id}" />

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Tên đăng nhập</label>
                    <input type="text" class="form-control bg-light" value="${u.username}" readonly>
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Đặt lại mật khẩu mới (bỏ trống nếu giữ cũ)</label>
                    <input type="password" name="newPassword" class="form-control" placeholder="Chỉ nhập nếu muốn đổi mật khẩu">
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Họ và tên <span class="text-danger">*</span></label>
                    <input type="text" name="fullname" class="form-control" value="${u.fullname}" required>
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Email <span class="text-danger">*</span></label>
                    <input type="email" name="email" class="form-control" value="${u.email}" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Số điện thoại</label>
                    <input type="text" name="phone" class="form-control" value="${u.phone}">
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Vai trò (Role)</label>
                    <select name="roleid" class="form-select">
                        <option value="5" ${u.roleid == 5 ? 'selected' : ''}>Thành viên (User)</option>
                        <option value="2" ${u.roleid == 2 ? 'selected' : ''}>Quản lý (Manager)</option>
                        <option value="1" ${u.roleid == 1 ? 'selected' : ''}>Quản trị viên (Admin)</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Trạng thái</label>
                    <select name="status" class="form-select">
                        <option value="1" ${u.status == 1 ? 'selected' : ''}>Hoạt động</option>
                        <option value="0" ${u.status != 1 ? 'selected' : ''}>Chưa kích hoạt / Khóa</option>
                    </select>
                </div>
                <div class="col-12">
                    <label class="form-label fw-semibold d-block">Ảnh đại diện hiện tại &amp; Thay mới</label>
                    <c:if test="${not empty u.avatar}">
                        <img src="${u.avatar.startsWith('http') ? u.avatar : ctx.concat('/image?fname=').concat(u.avatar)}"
                             class="rounded-circle border mb-2" style="width: 72px; height: 72px; object-fit: cover;" alt="Avatar">
                    </c:if>
                    <input type="file" name="avatarFile" class="form-control mb-2" accept="image/*">
                    <input type="text" name="avatarUrl" class="form-control" value="${u.avatar}">
                </div>
            </div>

            <div class="mt-4 pt-3 border-top">
                <button type="submit" class="btn btn-warning px-4 me-2">
                    <i class="fa fa-save me-1"></i> Cập nhật tài khoản
                </button>
                <a href="${ctx}/admin/users" class="btn btn-secondary px-3">Hủy bỏ</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>