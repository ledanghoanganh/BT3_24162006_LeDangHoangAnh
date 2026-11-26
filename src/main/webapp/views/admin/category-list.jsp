<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/common/taglib.jsp" %>
<c:if test="${empty sessionScope.account || (sessionScope.account.roleid != 1 && sessionScope.account.roleid != 2)}">
	<c:redirect url="/login" />
</c:if>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Quản lý danh mục - Dashboard Admin</title>
	<style>
		.page-title { color: #ff0000; font-size: 26px; font-weight: 700; margin-top: 0; margin-bottom: 4px; }
		.page-subtitle { color: #666666; font-size: 14px; margin-bottom: 20px; }
		.admin-panel { background: #ffffff; border: 1px solid #e0e0e0; border-radius: 6px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
		.admin-panel-header { background-color: #f7f7f7; border-bottom: 1px solid #e0e0e0; padding: 14px 20px; font-weight: 600; color: #333333; font-size: 15px; display: flex; justify-content: space-between; align-items: center; }
		.admin-panel-body { padding: 20px; }
		.cate-img-circle { width: 70px; height: 70px; border-radius: 50%; background-color: #f2f3f5; display: inline-flex; align-items: center; justify-content: center; overflow: hidden; }
		.cate-img-circle img { max-width: 80%; max-height: 80%; object-fit: contain; }
	</style>
</head>
<body>
<div class="d-flex justify-content-between align-items-center mb-3">
	<div>
		<h1 class="page-title"><i class="fa fa-folder-open text-danger me-2"></i>Quản lý danh mục</h1>
		<p class="page-subtitle mb-0">Tìm kiếm, phân trang và quản lý danh mục hệ thống</p>
	</div>
	<a href="${ctx}/admin/categories/add" class="btn btn-success">
		<i class="fa fa-plus me-1"></i> Thêm danh mục mới
	</a>
</div>

<c:if test="${not empty message}">
	<div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
		<i class="fa fa-check-circle me-2"></i> ${message}
		<button type="button" class="btn-close" data-bs-dismiss="alert"></button>
	</div>
</c:if>

<div class="admin-panel">
	<div class="admin-panel-header">
		<span><i class="fa fa-list me-1"></i> Danh sách danh mục</span>
		<span class="badge bg-primary">Tổng: ${categoryPage.totalElements} danh mục</span>
	</div>
	<div class="admin-panel-body">
		<!-- Toolbar: Page Size & Search Server-side -->
		<div class="row g-2 align-items-center justify-content-between mb-3">
			<div class="col-auto">
				<form action="${ctx}/admin/categories/searchpaginated" method="get" class="d-flex align-items-center gap-2">
					<input type="hidden" name="name" value="${name}" />
					<label class="small text-muted mb-0">Hiển thị:</label>
					<select name="size" class="form-select form-select-sm w-auto" onchange="this.form.submit()">
						<option ${categoryPage.size == 3 ? 'selected' : ''} value="3">3</option>
						<option ${categoryPage.size == 5 ? 'selected' : ''} value="5">5</option>
						<option ${categoryPage.size == 10 ? 'selected' : ''} value="10">10</option>
						<option ${categoryPage.size == 15 ? 'selected' : ''} value="15">15</option>
						<option ${categoryPage.size == 20 ? 'selected' : ''} value="20">20</option>
					</select>
					<span class="small text-muted">dòng / trang</span>
				</form>
			</div>

			<div class="col-auto">
				<form action="${ctx}/admin/categories/searchpaginated" method="get" class="d-flex gap-2">
					<input type="hidden" name="size" value="${categoryPage.size}" />
					<div class="input-group input-group-sm">
						<input type="text" name="name" value="${name}" class="form-control" placeholder="Nhập từ khóa để tìm..." style="min-width: 240px;">
						<button type="submit" class="btn btn-primary">
							<i class="fa fa-search me-1"></i> Search
						</button>
						<c:if test="${not empty name}">
							<a href="${ctx}/admin/categories/searchpaginated?size=${categoryPage.size}" class="btn btn-outline-secondary">Xóa lọc</a>
						</c:if>
					</div>
				</form>
			</div>
		</div>

		<!-- Bảng Dữ Liệu -->
		<c:choose>
			<c:when test="${!categoryPage.hasContent()}">
				<div class="text-center py-5 text-muted">
					<i class="fa fa-folder-open fa-2x mb-2 d-block"></i> Không tìm thấy danh mục nào.
				</div>
			</c:when>
			<c:otherwise>
				<div class="table-responsive">
					<table class="table table-hover align-middle">
						<thead class="table-light">
						<tr>
							<th style="width: 70px;">STT</th>
							<th style="width: 120px;">Hình ảnh</th>
							<th>Tên danh mục</th>
							<th style="width: 130px;">Trạng thái</th>
							<th style="width: 170px;">Hành động</th>
						</tr>
						</thead>
						<tbody>
						<c:forEach items="${categoryPage.content}" var="cate" varStatus="STT">
							<tr>
								<td class="fw-bold text-muted">${categoryPage.number * categoryPage.size + STT.index + 1}</td>
								<td>
									<div class="cate-img-circle">
										<c:choose>
											<c:when test="${not empty cate.images && cate.images.startsWith('http')}">
												<c:set var="imgUrl" value="${cate.images}" />
											</c:when>
											<c:when test="${not empty cate.images}">
												<c:url value="/image?fname=${cate.images}" var="imgUrl" />
											</c:when>
											<c:otherwise>
												<c:set var="imgUrl" value="https://via.placeholder.com/100?text=No+Image" />
											</c:otherwise>
										</c:choose>
										<img src="${imgUrl}" alt="${cate.categoryname}"
											 onerror="this.src='https://via.placeholder.com/100?text=No+Image'" />
									</div>
								</td>
								<td class="fw-semibold">${cate.categoryname}</td>
								<td>
									<c:choose>
										<c:when test="${cate.status == 1}">
											<span class="badge bg-success px-3 py-2">Hoạt động</span>
										</c:when>
										<c:otherwise>
											<span class="badge bg-danger px-3 py-2">Khóa</span>
										</c:otherwise>
									</c:choose>
								</td>
								<td>
									<a href="${ctx}/admin/categories/edit/${cate.categoryid}" class="btn btn-sm btn-outline-primary me-1">
										<i class="fa fa-pencil me-1"></i>Sửa
									</a>
									<a href="${ctx}/admin/categories/delete/${cate.categoryid}" class="btn btn-sm btn-outline-danger"
									   onclick="return confirm('Bạn có chắc chắn muốn xóa danh mục này?');">
										<i class="fa fa-trash me-1"></i>Xóa
									</a>
								</td>
							</tr>
						</c:forEach>
						</tbody>
					</table>
				</div>
			</c:otherwise>
		</c:choose>

		<!-- Thanh Phân Trang Bootstrap 5 -->
		<c:if test="${categoryPage.totalPages > 1}">
			<nav aria-label="Phân trang danh mục" class="mt-3">
				<ul class="pagination justify-content-center mb-0">
					<c:forEach items="${pageNumbers}" var="pageNumber">
						<li class="page-item ${pageNumber == categoryPage.number + 1 ? 'active' : ''}">
							<a class="page-link"
							   href="${ctx}/admin/categories/searchpaginated?name=${name}&size=${categoryPage.size}&page=${pageNumber}">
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