<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<jsp:include page="../inc/header.jsp" />
<jsp:include page="../inc/navbar.jsp" />

<!-- Trang Quan tri: AdminServlet setAttribute "lstRecipe", "lstUser",
     "lstCategory", "catNames", "userNames", "catCounts", "totalRecipes",
     "totalUsers", "totalCategories", "userPosted", "title". -->
<div class="container my-5">
    <header class="mb-4">
        <div class="bv-section-head">
            <h3>Quản trị</h3>
            <span class="rule"></span>
        </div>
        <p class="mt-2">Chỉ tài khoản admin mới thấy trang này.</p>
    </header>

    <c:if test="${not empty error_admin}">
        <div class="alert alert-danger">${error_admin}</div>
        <c:remove var="error_admin"/>
    </c:if>
    <c:if test="${not empty msg_admin}">
        <div class="alert alert-success">${msg_admin}</div>
        <c:remove var="msg_admin"/>
    </c:if>

    <div class="row mb-5">
        <div class="col-md-3 mb-3">
            <div class="card recipe-card"><div class="card-body text-center">
                <h2>${totalRecipes}</h2><p class="card-text mb-0">công thức</p>
            </div></div>
        </div>
        <div class="col-md-3 mb-3">
            <div class="card recipe-card"><div class="card-body text-center">
                <h2>${userPosted}</h2><p class="card-text mb-0">món người dùng đăng</p>
            </div></div>
        </div>
        <div class="col-md-3 mb-3">
            <div class="card recipe-card"><div class="card-body text-center">
                <h2>${totalUsers}</h2><p class="card-text mb-0">tài khoản</p>
            </div></div>
        </div>
        <div class="col-md-3 mb-3">
            <div class="card recipe-card"><div class="card-body text-center">
                <h2>${totalCategories}</h2><p class="card-text mb-0">danh mục</p>
            </div></div>
        </div>
    </div>

    <h4 class="mb-3">Món chờ duyệt (${pendingCount} món)</h4>
    <c:if test="${pendingCount == 0}">
        <p class="text-muted mb-5">Không có món nào chờ duyệt.</p>
    </c:if>
    <c:if test="${pendingCount > 0}">
    <div class="table-responsive mb-5">
    <table class="table table-dark table-striped align-middle">
        <thead><tr><th>ID</th><th>Tên món</th><th>Danh mục</th><th>Người đăng</th><th></th></tr></thead>
        <tbody>
        <c:forEach items="${lstRecipe}" var="recipe">
          <c:if test="${recipe.status==false}">
            <tr>
                <td>${recipe.id}</td>
                <td><a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}">${recipe.name}</a></td>
                <td>${catNames[recipe.id_category]}</td>
                <td>
                    <c:choose>
                        <c:when test="${recipe.id_user == 0}"><span class="text-muted">Món mẫu</span></c:when>
                        <c:otherwise>${userNames[recipe.id_user]}</c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <form action="${pageContext.request.contextPath}/admin" method="post" class="d-inline">
                        <input type="hidden" name="action" value="approveRecipe"/>
                        <input type="hidden" name="id" value="${recipe.id}"/>
                        <button type="submit" class="btn btn-sm btn-success">✓ Duyệt</button>
                    </form>
                    <form action="${pageContext.request.contextPath}/admin" method="post" class="d-inline" onsubmit="return confirm('Từ chối món &quot;${recipe.name}&quot;? Món sẽ bị xóa và không lấy lại được.');">
                        <input type="hidden" name="action" value="rejectRecipe"/>
                        <input type="hidden" name="id" value="${recipe.id}"/>
                        <button type="submit" class="btn btn-sm btn-danger">✕ Từ chối</button>
                    </form>
                </td>
            </tr>
          </c:if>
        </c:forEach>
        </tbody>
    </table>
    </div>
    </c:if>

    <h4 class="mb-3">Quản lý món ăn (${totalRecipes} món)</h4>
    <div class="table-responsive mb-5">
    <table class="table table-dark table-striped align-middle">
        <thead><tr><th>ID</th><th>Tên món</th><th>Danh mục</th><th>Người đăng</th><th>Trạng thái</th><th></th></tr></thead>
        <tbody>
        <c:forEach items="${lstRecipe}" var="recipe">
            <tr>
                <td>${recipe.id}</td>
                <td><a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}">${recipe.name}</a></td>
                <td>${catNames[recipe.id_category]}</td>
                <td>
                    <c:choose>
                        <c:when test="${recipe.id_user == 0}"><span class="text-muted">Món mẫu</span></c:when>
                        <c:otherwise>${userNames[recipe.id_user]}</c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${recipe.status==true}"><span class="badge bg-success">Đã duyệt</span></c:when>
                        <c:otherwise><span class="badge bg-warning text-dark">Chờ duyệt</span></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <form action="${pageContext.request.contextPath}/admin" method="post" class="d-inline" onsubmit="return confirm('Xóa món &quot;${recipe.name}&quot;? Món sẽ biến mất khỏi web và không lấy lại được.');">
                        <input type="hidden" name="action" value="deleteRecipe"/>
                        <input type="hidden" name="id" value="${recipe.id}"/>
                        <button type="submit" class="btn btn-sm btn-danger">🗑 Xóa</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>

    <h4 class="mb-3">Quản lý danh mục</h4>
    <div class="table-responsive mb-4">
    <table class="table table-dark table-striped align-middle">
        <thead><tr><th>ID</th><th>Tên danh mục</th><th>Số món</th><th>Đổi tên</th><th></th></tr></thead>
        <tbody>
        <c:forEach items="${lstCategory}" var="category">
            <tr>
                <td>${category.id}</td>
                <td>${category.name}</td>
                <td>${catCounts[category.id] == null ? 0 : catCounts[category.id]}</td>
                <td>
                    <form action="${pageContext.request.contextPath}/admin" method="post" class="d-flex gap-2">
                        <input type="hidden" name="action" value="renameCategory"/>
                        <input type="hidden" name="id" value="${category.id}"/>
                        <input type="text" class="form-control form-control-sm" name="newName" value="${category.name}" required/>
                        <button type="submit" class="btn btn-sm btn-bepviet">Đổi tên</button>
                    </form>
                </td>
                <td>
                    <form action="${pageContext.request.contextPath}/admin" method="post" class="d-inline" onsubmit="return confirm('Xóa danh mục &quot;${category.name}&quot;? Chỉ xóa được khi danh mục không còn món nào.');">
                        <input type="hidden" name="action" value="deleteCategory"/>
                        <input type="hidden" name="id" value="${category.id}"/>
                        <button type="submit" class="btn btn-sm btn-danger">🗑 Xóa</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
    <form action="${pageContext.request.contextPath}/admin" method="post" class="d-flex gap-2 mb-5" style="max-width: 480px;">
        <input type="hidden" name="action" value="addCategory"/>
        <input type="text" class="form-control" name="name" placeholder="Tên danh mục mới (ví dụ: Món khai vị)" required/>
        <button type="submit" class="btn btn-bepviet">+ Thêm danh mục</button>
    </form>

    <h4 class="mb-3">Tài khoản (${totalUsers})</h4>
    <div class="table-responsive">
    <table class="table table-dark table-striped align-middle">
        <thead><tr><th>ID</th><th>Tên</th><th>Email</th><th>Số điện thoại</th><th>Vai trò</th></tr></thead>
        <tbody>
        <c:forEach items="${lstUser}" var="u">
            <tr>
                <td>${u.id}</td>
                <td>${u.name}</td>
                <td>${u.email}</td>
                <td>${u.phone}</td>
                <td>
                    <c:choose>
                        <c:when test="${u.role == 'admin'}"><span class="badge bg-warning text-dark">admin</span></c:when>
                        <c:otherwise><span class="badge bg-secondary">user</span></c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
    <p class="mt-3"><a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light">← Quay lại trang chủ</a></p>
</div>

<jsp:include page="../inc/footer.jsp" />
