<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/common/taglib.jsp" %>
<c:if test="${empty sessionScope.account || sessionScope.account.roleid != 1}">
    <c:redirect url="/admin/categories" />
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý Người dùng - Dashboard Admin</title>
    <style>
        .page-title { color: #ff0000; font-size: 26px; font-weight: 700; margin-top: 0; margin-bottom: 4px; }
        .page-subtitle { color: #666666; font-size: 14px; margin-bottom: 20px; }
        .admin-panel { background: #ffffff; border: 1px solid #e0e0e0; border-radius: 6px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
        .admin-panel-header { background-color: #f7f7f7; border-bottom: 1px solid #e0e0e0; padding: 14px 20px; font-weight: 600; color: #333333; font-size: 15px; display: flex; justify-content: space-between; align-items: center; }
        .admin-panel-body { padding: 20px; }
        .user-avatar-sm { width: 46px; height: 46px; border-radius: 50%; object-fit: cover; border: 1px solid #dee2e6; }
    </style>
</head>
<body>
<div class="d-flex justify-content-between align-items-center mb-3">
    <div>
        <h1 class="page-title"><i class="fa fa-users text-danger me-2"></i>Quản lý Người dùng</h1>
        <p class="page-subtitle mb-0">Thêm, sửa, xóa, tìm kiếm và phân trang tài khoản trong hệ thống</p>
    </div>
    <a href="${ctx}/admin/users/add" class="btn btn-success">
        <i class="fa fa-user-plus me-1"></i> Thêm người dùng mới
    </a>
</div>

<c:if test="${not empty message}">
    <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
        <i class="fa fa-check-circle me-2"></i> ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-danger alert-dismissible fade show shadow-sm" role="alert">
        <i class="fa fa-exclamation-triangle me-2"></i> ${error}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>

<div class="admin-panel">
    <div class="admin-panel-header">
        <span><i class="fa fa-list me-1"></i> Danh sách tài khoản</span>
        <span class="badge bg-primary">Tổng: ${userPage.totalElements} tài khoản</span>
    </div>
    <div class="admin-panel-body">
        <!-- Toolbar: Page Size & Search -->
        <div class="row g-2 align-items-center justify-content-between mb-3">
            <div class="col-auto">
                <form action="${ctx}/admin/users/searchpaginated" method="get" class="d-flex align-items-center gap-2">
                    <input type="hidden" name="keyword" value="${keyword}" />
                    <label class="small text-muted mb-0">Hiển thị:</label>
                    <select name="size" class="form-select form-select-sm w-auto" onchange="this.form.submit()">
                        <option ${userPage.size == 5 ? 'selected' : ''} value="5">5</option>
                        <option ${userPage.size == 10 ? 'selected' : ''} value="10">10</option>
                        <option ${userPage.size == 15 ? 'selected' : ''} value="15">15</option>
                        <option ${userPage.size == 20 ? 'selected' : ''} value="20">20</option>
                    </select>
                    <span class="small text-muted">tài khoản / trang</span>
                </form>
            </div>

            <div class="col-auto">
                <form action="${ctx}/admin/users/searchpaginated" method="get" class="d-flex gap-2">
                    <input type="hidden" name="size" value="${userPage.size}" />
                    <div class="input-group input-group-sm">
                        <input type="text" name="keyword" value="${keyword}" class="form-control"
                               placeholder="Tìm username, họ tên, email, SĐT..." style="min-width: 260px;">
                        <button type="submit" class="btn btn-primary">
                            <i class="fa fa-search me-1"></i> Tìm kiếm
                        </button>
                        <c:if test="${not empty keyword}">
                            <a href="${ctx}/admin/users/searchpaginated?size=${userPage.size}" class="btn btn-outline-secondary">Xóa lọc</a>
                        </c:if>
                    </div>
                </form>
            </div>
        </div>

        <c:choose>
            <c:when test="${!userPage.hasContent()}">
                <div class="text-center py-5 text-muted">
                    <i class="fa fa-user-slash fa-2x mb-2 d-block"></i> Không tìm thấy người dùng nào.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                        <tr>
                            <th style="width: 60px;">STT</th>
                            <th style="width: 75px;">Avatar</th>
                            <th>Tài khoản / Họ tên</th>
                            <th>Email / SĐT</th>
                            <th style="width: 120px;">Vai trò</th>
                            <th style="width: 125px;">Trạng thái</th>
                            <th style="width: 165px;">Hành động</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${userPage.content}" var="u" varStatus="STT">
                            <tr>
                                <td class="fw-bold text-muted">${userPage.number * userPage.size + STT.index + 1}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty u.avatar && u.avatar.startsWith('http')}">
                                            <img src="${u.avatar}" class="user-avatar-sm" alt="${u.username}" />
                                        </c:when>
                                        <c:when test="${not empty u.avatar}">
                                            <img src="${ctx}/image?fname=${u.avatar}" class="user-avatar-sm" alt="${u.username}" />
                                        </c:when>
                                        <c:otherwise>
                                            <img src="https://via.placeholder.com/60?text=U" class="user-avatar-sm" alt="${u.username}" />
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="fw-bold text-dark">${not empty u.fullname ? u.fullname : u.username}</div>
                                    <div class="small text-muted">@${u.username}</div>
                                </td>
                                <td>
                                    <div class="small"><i class="fa fa-envelope me-1 text-primary"></i>${u.email}</div>
                                    <div class="small text-muted"><i class="fa fa-phone me-1"></i>${not empty u.phone ? u.phone : 'Chưa cập nhật'}</div>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.roleid == 1}"><span class="badge bg-danger">Admin</span></c:when>
                                        <c:when test="${u.roleid == 2}"><span class="badge bg-warning text-dark">Manager</span></c:when>
                                        <c:otherwise><span class="badge bg-info text-dark">User</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.status == 1}"><span class="badge bg-success">Hoạt động</span></c:when>
                                        <c:otherwise><span class="badge bg-secondary">Chưa kích hoạt</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${ctx}/admin/users/edit/${u.id}" class="btn btn-sm btn-outline-primary me-1">
                                        <i class="fa fa-pencil me-1"></i>Sửa
                                    </a>
                                    <c:if test="${sessionScope.account.id != u.id}">
                                        <a href="${ctx}/admin/users/delete/${u.id}" class="btn btn-sm btn-outline-danger"
                                           onclick="return confirm('Bạn chắc chắn muốn xóa tài khoản ${u.username}?');">
                                            <i class="fa fa-trash me-1"></i>Xóa
                                        </a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>

        <!-- Thanh Phân Trang -->
        <c:if test="${userPage.totalPages > 1}">
            <nav aria-label="Phân trang người dùng" class="mt-3">
                <ul class="pagination justify-content-center mb-0">
                    <c:forEach items="${pageNumbers}" var="pageNumber">
                        <li class="page-item ${pageNumber == userPage.number + 1 ? 'active' : ''}">
                            <a class="page-link"
                               href="${ctx}/admin/users/searchpaginated?keyword=${keyword}&size=${userPage.size}&page=${pageNumber}">
                                    ${pageNumber}
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </nav>
        </c:if>
    </div>
</div>
</body>
</html>