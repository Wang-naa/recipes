<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<jsp:include page="../inc/header.jsp" />
<jsp:include page="../inc/navbar.jsp" />

<!-- Mon cua toi: MyRecipesServlet setAttribute "lstRecipe", "lstCategory",
     "totalRecipes", "title". Chi hien mon do chinh tai khoan nay dang. -->
<div class="container my-5">
    <header class="mb-4">
        <div class="bv-section-head">
            <h3>Món của tôi</h3>
            <span class="count">${totalRecipes} món</span>
            <span class="rule"></span>
        </div>
        <p class="mt-2">Các món bạn đã đăng lên Bếp Việt. Bấm vào món để xem, sửa hoặc xóa.</p>
    </header>

    <c:if test="${totalRecipes == 0}">
        <div class="alert alert-secondary">
            Bạn chưa đăng món nào.
            <a href="${pageContext.request.contextPath}/add-recipe">Đăng món đầu tiên →</a>
        </div>
    </c:if>

    <div class="row">
        <c:forEach items="${lstRecipe}" var="recipe">
            <div class="col-lg-3 col-md-6 d-flex">
            <div class="card w-100 my-2 shadow-2-strong recipe-card">
                <div class="position-relative">
                <c:choose>
                    <c:when test="${fn:startsWith(recipe.image, 'http')}">
                        <img src="${recipe.image}" class="card-img-top" style="aspect-ratio: 4/3; object-fit: cover;" alt="${recipe.name}"/>
                    </c:when>
                    <c:otherwise>
                        <img src="${pageContext.request.contextPath}/assets/images/${recipe.image}" class="card-img-top" style="aspect-ratio: 4/3; object-fit: cover;" alt="${recipe.name}"/>
                    </c:otherwise>
                </c:choose>
                <c:choose>
                    <c:when test="${recipe.difficulty=='Dễ'}"><span class="bv-diff bv-diff-de">Dễ</span></c:when>
                    <c:when test="${recipe.difficulty=='Khó'}"><span class="bv-diff bv-diff-kho">Khó</span></c:when>
                    <c:otherwise><span class="bv-diff bv-diff-tb">Trung bình</span></c:otherwise>
                </c:choose>
                </div>
                <div class="card-body d-flex flex-column">
                    <h5 class="card-title">${recipe.name}</h5>
                    <c:if test="${recipe.status==false}">
                        <span class="badge bg-warning text-dark mb-2">⏳ Chờ admin duyệt</span>
                    </c:if>
                    <p class="card-text">${recipe.time} phút &bull; ${recipe.difficulty} &bull; ${recipe.servings} khẩu phần</p>
                    <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                        <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                        <a href="${pageContext.request.contextPath}/edit-recipe?id=${recipe.id}" class="btn btn-outline-warning shadow-0" title="Sửa món này">✏️ Sửa</a>
                    </div>
                </div>
            </div>
        </div>
        </c:forEach>
    </div>
    <p class="mt-3"><a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light">← Quay lại trang chủ</a></p>
</div>

<jsp:include page="../inc/footer.jsp" />
