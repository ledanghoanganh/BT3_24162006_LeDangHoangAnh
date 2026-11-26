<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/common/taglib.jsp" %>
<c:if test="${empty sessionScope.account || sessionScope.account.roleid != 1}">
    <c:redirect url="/admin/categories" />
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thêm Người dùng Mới - Dashboard Admin</title>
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
    <h1 class="page-title"><i class="fa fa-user-plus text-danger me-2"></i>Thêm Người dùng Mới</h1>
    <p class="page-subtitle mb-0">Tạo tài khoản mới cho quản trị viên hoặc thành viên</p>
</div>

<div class="admin-panel">
    <div class="admin-panel-header">
        <i class="fa fa-id-card me-1"></i> Thông tin tài khoản mới
    </div>
    <div class="admin-panel-body">
        <c:if test="${not empty error}">
            <div class="alert alert-danger py-2 mb-3"><i class="fa fa-exclamation-triangle me-1"></i> ${error}</div>
        </c:if>

        <form action="${ctx}/admin/users/insert" method="post" enctype="multipart/form-data">
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Tên đăng nhập <span class="text-danger">*</span></label>
                    <input type="text" name="username" class="form-control" required placeholder="Tối thiểu 3 ký tự" autofocus>
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Mật khẩu <span class="text-danger">*</span></label>
                    <input type="password" name="password" class="form-control" required placeholder="Tối thiểu 6 ký tự">
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Họ và tên <span class="text-danger">*</span></label>
                    <input type="text" name="fullname" class="form-control" required placeholder="Nguyễn Văn A">
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold">Email <span class="text-danger">*</span></label>
                    <input type="email" name="email" class="form-control" required placeholder="example@gmail.com">
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Số điện thoại</label>
                    <input type="text" name="phone" class="form-control" placeholder="0912345678">
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Vai trò (Role)</label>
                    <select name="roleid" class="form-select">
                        <option value="5" selected>Thành viên (User)</option>
                        <option value="2">Quản lý (Manager)</option>
                        <option value="1">Quản trị viên (Admin)</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold">Trạng thái</label>
                    <select name="status" class="form-select">
                        <option value="1" selected>Hoạt động</option>
                        <option value="0">Chưa kích hoạt / Khóa</option>
                    </select>
                </div>
                <div class="col-12">
                    <label class="form-label fw-semibold">Ảnh đại diện (Upload lên Cloudinary hoặc dán URL)</label>
                    <input type="file" name="avatarFile" class="form-control mb-2" accept="image/*">
                    <input type="text" name="avatarUrl" class="form-control" placeholder="Hoặc dán URL ảnh trực tiếp...">
                </div>
            </div>

            <div class="mt-4 pt-3 border-top">
                <button type="submit" class="btn btn-primary px-4 me-2">
                    <i class="fa fa-save me-1"></i> Lưu tài khoản
                </button>
                <a href="${ctx}/admin/users" class="btn btn-secondary px-3">Hủy bỏ</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>