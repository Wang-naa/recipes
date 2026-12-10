<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<jsp:include page="../inc/header.jsp" />
<jsp:include page="../inc/navbar.jsp" />

<!-- Chi tiet cong thuc: RecipeServlet setAttribute "recipe", "lstCategory", "lstRelated", "title" -->
<div class="container my-5">
    <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
            <li class="breadcrumb-item active" aria-current="page">${recipe.name}</li>
        </ol>
    </nav>

    <div class="row">
        <div class="col-lg-6">
            <div class="bv-detail-wrap shadow">
                <c:choose>
                    <c:when test="${fn:startsWith(recipe.image, 'http')}">
                        <img src="${recipe.image}" class="bv-detail-bg" alt="" aria-hidden="true"/>
                        <img src="${recipe.image}" class="bv-detail-img" alt="${recipe.name}"/>
                    </c:when>
                    <c:otherwise>
                        <img src="${pageContext.request.contextPath}/assets/images/${recipe.image}" class="bv-detail-bg" alt="" aria-hidden="true"/>
                        <img src="${pageContext.request.contextPath}/assets/images/${recipe.image}" class="bv-detail-img" alt="${recipe.name}"/>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="col-lg-6 d-flex flex-column justify-content-center">
            <h1>${recipe.name}</h1>
            <c:if test="${recipe.status==false}">
                <div class="alert alert-warning">⏳ Món này đang chờ admin duyệt — chỉ bạn và admin xem được.</div>
            </c:if>
            <p>
                <span class="badge badge-bepviet">${recipe.time} phút</span>
                <span class="badge bg-secondary">${recipe.servings} khẩu phần</span>
                <span class="badge bg-warning text-dark">Độ khó: ${recipe.difficulty}</span>
                <span class="badge bg-secondary">👁 ${recipe.luot_xem} lượt xem</span>
            </p>
            <p class="lead">${recipe.description}</p>
            <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light">← Quay lại trang chủ</a>
            <button type="button" class="btn btn-outline-danger fav-btn" data-fav="${recipe.id}">♥ Lưu vào yêu thích</button>
            <!-- Nut Xoa: chi hien khi dang dang nhap VA dung la nguoi da dang mon nay
                 (recipe.id_user == user.id). Mon mau cua web (id_user NULL -> 0)
                 khong hien nut nay voi bat ky ai. -->
            <c:if test="${user != null && recipe.id_user == user.id}">
                <a href="${pageContext.request.contextPath}/edit-recipe?id=${recipe.id}" class="btn btn-outline-warning">✏️ Sửa món này</a>
                <form action="${pageContext.request.contextPath}/delete-recipe" method="post" class="d-inline" onsubmit="return confirm('Xóa món này? Món sẽ biến mất khỏi web và không lấy lại được.');">
                    <input type="hidden" name="id" value="${recipe.id}"/>
                    <button type="submit" class="btn btn-danger">🗑 Xóa món này</button>
                </form>
            </c:if>
        </div>
    </div>

    <div class="row mt-5">
        <div class="col-lg-5">
            <h3>Nguyên liệu</h3>
            <ul class="list-group bv-ing-list">
                <c:forEach items="${fn:split(recipe.ingredients, ';')}" var="item">
                    <li class="list-group-item">${item}</li>
                </c:forEach>
            </ul>
        </div>
        <div class="col-lg-7">
            <h3>Các bước thực hiện <span class="text-muted" style="font-size: 1rem;">(${fn:length(fn:split(recipe.steps, ';'))} bước)</span></h3>
            <ol class="bv-steps">
                <c:forEach items="${fn:split(recipe.steps, ';')}" var="step" varStatus="st">
                    <li class="bv-step">
                        <span class="bv-step-num">${st.count}</span>
                        <span class="bv-step-text">${step}</span>
                    </li>
                </c:forEach>
            </ol>
        </div>
    </div>

    <!-- Cam xuc kieu Cookpad: 3 nut 😋/❤️/👏 + so luot tung loai.
         RecipeServlet setAttribute camXucCounts (Map loai -> so luot) +
         myCamXuc (loai cua chinh nguoi xem, null neu chua bam / chua dang
         nhap). Moi tai khoan chi co 1 cam xuc / mon: bam lai nut da chon
         thi bo, bam nut khac thi doi (CamXucServlet -> CamXucDao.react).
         Khach chi xem duoc so luot (nut bi khoa). -->
    <section class="mt-5">
        <header class="mb-4">
            <div class="bv-section-head">
                <h3>Bạn thấy món này thế nào?</h3>
                <span class="rule"></span>
            </div>
        </header>
        <div>
            <form action="${pageContext.request.contextPath}/cam-xuc" method="post" class="d-inline">
                <input type="hidden" name="id" value="${recipe.id}"/>
                <input type="hidden" name="loai" value="ngon"/>
                <button type="submit" class="btn ${myCamXuc == 'ngon' ? 'btn-warning' : 'btn-outline-light'} me-2" ${user == null ? 'disabled' : ''} title="Ngon quá">😋 Ngon quá ${camXucCounts.ngon}</button>
            </form>
            <form action="${pageContext.request.contextPath}/cam-xuc" method="post" class="d-inline">
                <input type="hidden" name="id" value="${recipe.id}"/>
                <input type="hidden" name="loai" value="yeu"/>
                <button type="submit" class="btn ${myCamXuc == 'yeu' ? 'btn-warning' : 'btn-outline-light'} me-2" ${user == null ? 'disabled' : ''} title="Yêu thích">❤️ Yêu thích ${camXucCounts.yeu}</button>
            </form>
            <form action="${pageContext.request.contextPath}/cam-xuc" method="post" class="d-inline">
                <input type="hidden" name="id" value="${recipe.id}"/>
                <input type="hidden" name="loai" value="tuyet"/>
                <button type="submit" class="btn ${myCamXuc == 'tuyet' ? 'btn-warning' : 'btn-outline-light'} me-2" ${user == null ? 'disabled' : ''} title="Tuyệt vời">👏 Tuyệt vời ${camXucCounts.tuyet}</button>
            </form>
        </div>
        <c:if test="${user == null}">
            <p class="text-muted mt-2"><a href="${pageContext.request.contextPath}/login">Đăng nhập</a> để bày tỏ cảm xúc với món này.</p>
        </c:if>
        <c:if test="${myCamXuc != null}">
            <p class="text-muted mt-2">Bấm lại nút đã chọn để bỏ cảm xúc, hoặc bấm nút khác để đổi.</p>
        </c:if>
    </section>

    <c:if test="${not empty lstRelated}">
    <section class="mt-5">
        <header class="mb-4">
            <div class="bv-section-head">
                <h3>Món liên quan</h3>
                <span class="rule"></span>
            </div>
        </header>
        <div class="row">
            <c:forEach items="${lstRelated}" var="rel">
                <div class="col-lg-3 col-md-6 d-flex">
                    <div class="card w-100 my-2 shadow-2-strong recipe-card">
                        <div class="position-relative">
                        <c:choose>
                            <c:when test="${fn:startsWith(rel.image, 'http')}">
                                <img src="${rel.image}" class="card-img-top" style="aspect-ratio: 4/3; object-fit: cover;" alt="${rel.name}"/>
                            </c:when>
                            <c:otherwise>
                                <img src="${pageContext.request.contextPath}/assets/images/${rel.image}" class="card-img-top" style="aspect-ratio: 4/3; object-fit: cover;" alt="${rel.name}"/>
                            </c:otherwise>
                        </c:choose>
                        <c:choose>
                            <c:when test="${rel.difficulty=='Dễ'}"><span class="bv-diff bv-diff-de">Dễ</span></c:when>
                            <c:when test="${rel.difficulty=='Khó'}"><span class="bv-diff bv-diff-kho">Khó</span></c:when>
                            <c:otherwise><span class="bv-diff bv-diff-tb">Trung bình</span></c:otherwise>
                        </c:choose>
                        </div>
                        <div class="card-body d-flex flex-column">
                            <h5 class="card-title">${rel.name}</h5>
                            <p class="card-text">${rel.time} phút &bull; ${rel.difficulty}</p>
                            <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                <a href="${pageContext.request.contextPath}/recipe?id=${rel.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                                <button type="button" class="btn btn-outline-danger shadow-0 fav-btn" data-fav="${rel.id}" title="Lưu vào yêu thích">♥</button>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </section>
    </c:if>
</div>

<jsp:include page="../inc/footer.jsp" />
