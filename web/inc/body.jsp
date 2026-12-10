<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<!--recipes-->
        <div id="danh-sach-mon"></div>
        <c:if test="${favOnly==true}">
        <section>
            <div class="container my-5">
                <header class="mb-4">
                    <div class="bv-section-head">
                        <h3>Món yêu thích của bạn</h3>
                        <span class="count">${totalRecipes} món</span>
                        <span class="rule"></span>
                    </div>
                </header>
                <form action="${pageContext.request.contextPath}/home" method="get" class="d-flex flex-wrap gap-2 align-items-center mb-4">
                    <c:if test="${not empty param.id_category}">
                        <input type="hidden" name="id_category" value="${param.id_category}" />
                    </c:if>
                    <c:if test="${not empty param.keyword}">
                        <input type="hidden" name="keyword" value="${param.keyword}" />
                    </c:if>
                    <c:if test="${not empty param.fav}">
                        <input type="hidden" name="fav" value="${param.fav}" />
                    </c:if>
                    <label class="form-label mb-0">Sắp xếp:</label>
                    <select name="sort" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="mac-dinh" ${(sort == 'mac-dinh' || empty sort) ? 'selected' : ''}>Mặc định</option>
                        <option value="ten-az" ${sort == 'ten-az' ? 'selected' : ''}>Tên A → Z</option>
                        <option value="ten-za" ${sort == 'ten-za' ? 'selected' : ''}>Tên Z → A</option>
                        <option value="nhanh-nhat" ${sort == 'nhanh-nhat' ? 'selected' : ''}>Nhanh nhất</option>
                        <option value="lau-nhat" ${sort == 'lau-nhat' ? 'selected' : ''}>Lâu nhất</option>
                        <option value="de-nhat" ${sort == 'de-nhat' ? 'selected' : ''}>Dễ nhất</option>
                        <option value="kho-nhat" ${sort == 'kho-nhat' ? 'selected' : ''}>Khó nhất</option>
                    </select>
                    <label class="form-label mb-0">Thời gian:</label>
                    <select name="maxTime" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="0" ${maxTime == 0 ? 'selected' : ''}>Mọi thời gian</option>
                        <option value="15" ${maxTime == 15 ? 'selected' : ''}>Dưới 15 phút</option>
                        <option value="30" ${maxTime == 30 ? 'selected' : ''}>Dưới 30 phút</option>
                        <option value="60" ${maxTime == 60 ? 'selected' : ''}>Dưới 60 phút</option>
                    </select>
                    <label class="form-label mb-0">Độ khó:</label>
                    <select name="difficulty" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="" ${empty difficulty ? 'selected' : ''}>Mọi độ khó</option>
                        <option value="Dễ" ${difficulty == 'Dễ' ? 'selected' : ''}>Dễ</option>
                        <option value="Trung bình" ${difficulty == 'Trung bình' ? 'selected' : ''}>Trung bình</option>
                        <option value="Khó" ${difficulty == 'Khó' ? 'selected' : ''}>Khó</option>
                    </select>
                </form>
                <div class="row">
                    <c:forEach items="${lstRecipe}" var="recipe">
                      <c:if test="${recipe.status==true}">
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
                                <p class="card-text">${recipe.time} phút &bull; ${recipe.difficulty} &bull; ${recipe.servings} khẩu phần</p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                                    <button type="button" class="btn btn-outline-danger shadow-0 fav-btn" data-fav="${recipe.id}" title="Lưu vào yêu thích">♥</button>
                                </div>
                            </div>
                        </div>
                    </div>
                      </c:if>
                    </c:forEach>
                </div>
                                <c:if test="${totalPages > 1}">
                <nav aria-label="Phân trang" class="mt-4">
                    <ul class="pagination justify-content-center">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${currentPage - 1}">← Trước</a>
                        </li>
                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${i}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${currentPage + 1}">Sau →</a>
                        </li>
                    </ul>
                </nav>
                </c:if>
<p class="mt-3"><a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light">← Xem tất cả món ăn</a></p>
            </div>
        </section>
        </c:if>

        <c:if test="${keyword!=null}">
        <section>
            <div class="container my-5">
                <header class="mb-4">
                    <div class="bv-section-head">
                        <h3>Kết quả tìm kiếm cho "${keyword}"</h3>
                        <span class="count">Tìm thấy ${totalRecipes} công thức</span>
                        <span class="rule"></span>
                    </div>
                </header>
                <form action="${pageContext.request.contextPath}/home" method="get" class="d-flex flex-wrap gap-2 align-items-center mb-4">
                    <c:if test="${not empty param.id_category}">
                        <input type="hidden" name="id_category" value="${param.id_category}" />
                    </c:if>
                    <c:if test="${not empty param.keyword}">
                        <input type="hidden" name="keyword" value="${param.keyword}" />
                    </c:if>
                    <c:if test="${not empty param.fav}">
                        <input type="hidden" name="fav" value="${param.fav}" />
                    </c:if>
                    <label class="form-label mb-0">Sắp xếp:</label>
                    <select name="sort" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="mac-dinh" ${(sort == 'mac-dinh' || empty sort) ? 'selected' : ''}>Mặc định</option>
                        <option value="ten-az" ${sort == 'ten-az' ? 'selected' : ''}>Tên A → Z</option>
                        <option value="ten-za" ${sort == 'ten-za' ? 'selected' : ''}>Tên Z → A</option>
                        <option value="nhanh-nhat" ${sort == 'nhanh-nhat' ? 'selected' : ''}>Nhanh nhất</option>
                        <option value="lau-nhat" ${sort == 'lau-nhat' ? 'selected' : ''}>Lâu nhất</option>
                        <option value="de-nhat" ${sort == 'de-nhat' ? 'selected' : ''}>Dễ nhất</option>
                        <option value="kho-nhat" ${sort == 'kho-nhat' ? 'selected' : ''}>Khó nhất</option>
                    </select>
                    <label class="form-label mb-0">Thời gian:</label>
                    <select name="maxTime" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="0" ${maxTime == 0 ? 'selected' : ''}>Mọi thời gian</option>
                        <option value="15" ${maxTime == 15 ? 'selected' : ''}>Dưới 15 phút</option>
                        <option value="30" ${maxTime == 30 ? 'selected' : ''}>Dưới 30 phút</option>
                        <option value="60" ${maxTime == 60 ? 'selected' : ''}>Dưới 60 phút</option>
                    </select>
                    <label class="form-label mb-0">Độ khó:</label>
                    <select name="difficulty" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="" ${empty difficulty ? 'selected' : ''}>Mọi độ khó</option>
                        <option value="Dễ" ${difficulty == 'Dễ' ? 'selected' : ''}>Dễ</option>
                        <option value="Trung bình" ${difficulty == 'Trung bình' ? 'selected' : ''}>Trung bình</option>
                        <option value="Khó" ${difficulty == 'Khó' ? 'selected' : ''}>Khó</option>
                    </select>
                </form>
                <div class="row">
                    <c:forEach items="${lstRecipe}" var="recipe">
                      <c:if test="${recipe.status==true}">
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
                                <p class="card-text">${recipe.time} phút &bull; ${recipe.difficulty} &bull; ${recipe.servings} khẩu phần</p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                                    <button type="button" class="btn btn-outline-danger shadow-0 fav-btn" data-fav="${recipe.id}" title="Lưu vào yêu thích">♥</button>
                                </div>
                            </div>
                        </div>
                    </div>
                      </c:if>
                    </c:forEach>
                </div>
                <c:if test="${totalPages > 1}">
                <nav aria-label="Phân trang" class="mt-4">
                    <ul class="pagination justify-content-center">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${currentPage - 1}">← Trước</a>
                        </li>
                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${i}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${currentPage + 1}">Sau →</a>
                        </li>
                    </ul>
                </nav>
                </c:if>
            </div>
        </section>
        </c:if>

        <c:if test="${keyword==null && id_category==null && favOnly!=true}">
        <!-- Muc "Mon xem nhieu nhat": 4 mon co luot_xem cao nhat (chi mon da
             duyet, HomeServlet nap san qua lstTopViewed). Chi hien o trang
             chu nhom theo danh muc, khong hien o che do tim kiem / 1 danh
             muc / yeu thich. -->
        <c:if test="${not empty lstTopViewed}">
        <section>
            <div class="container my-5">
                <header class="mb-4">
                    <div class="bv-section-head">
                        <h3>🔥 Món xem nhiều nhất</h3>
                        <span class="rule"></span>
                    </div>
                </header>
                <div class="row">
                    <c:forEach items="${lstTopViewed}" var="top" varStatus="st">
                        <div class="col-lg-3 col-md-6 d-flex">
                        <div class="card w-100 my-2 shadow-2-strong recipe-card">
                            <div class="position-relative">
                            <c:choose>
                                <c:when test="${fn:startsWith(top.image, 'http')}">
                                    <img src="${top.image}" class="card-img-top" style="aspect-ratio: 4/3; object-fit: cover;" alt="${top.name}"/>
                                </c:when>
                                <c:otherwise>
                                    <img src="${pageContext.request.contextPath}/assets/images/${top.image}" class="card-img-top" style="aspect-ratio: 4/3; object-fit: cover;" alt="${top.name}"/>
                                </c:otherwise>
                            </c:choose>
                            <span class="bv-diff" style="background-color: var(--bepviet); color: #fff;">#${st.count}</span>
                            </div>
                            <div class="card-body d-flex flex-column">
                                <h5 class="card-title">${top.name}</h5>
                                <p class="card-text">${top.time} phút &bull; ${top.difficulty} &bull; 👁 ${top.luot_xem} lượt xem</p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="${pageContext.request.contextPath}/recipe?id=${top.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                                    <button type="button" class="btn btn-outline-danger shadow-0 fav-btn" data-fav="${top.id}" title="Lưu vào yêu thích">♥</button>
                                </div>
                            </div>
                        </div>
                    </div>
                    </c:forEach>
                </div>
            </div>
        </section>
        </c:if>
        <c:forEach items="${lstCategory}" var="category">
        <c:set var="soMon" value="0"/>
        <c:forEach items="${lstRecipe}" var="r">
            <c:if test="${category.id == r.id_category && r.status==true}">
                <c:set var="soMon" value="${soMon + 1}"/>
            </c:if>
        </c:forEach>
        <c:if test="${soMon > 0}">
        <section>
            <div class="container my-5">
                <header class="mb-4">
                    <div class="bv-section-head">
                        <h3>${category.name}</h3>
                        <span class="count">${soMon} món</span>
                        <span class="rule"></span>
                    </div>
                </header>
                <div class="row">
                    <c:set var="dem" value="0"/>
                    <c:forEach items="${lstRecipe}" var="recipe">
                      <c:if test="${category.id == recipe.id_category && recipe.status==true && dem < 8}">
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
                                <p class="card-text">${recipe.time} phút &bull; ${recipe.difficulty} &bull; ${recipe.servings} khẩu phần</p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                                    <button type="button" class="btn btn-outline-danger shadow-0 fav-btn" data-fav="${recipe.id}" title="Lưu vào yêu thích">♥</button>
                                </div>
                            </div>
                        </div>
                    </div>
                      <c:set var="dem" value="${dem + 1}"/>
                      </c:if>
                    </c:forEach>
                </div>
                <c:if test="${soMon > 8}">
                    <p class="mt-3"><a href="${pageContext.request.contextPath}/home?id_category=${category.id}" class="btn btn-outline-light">Xem tất cả ${soMon} món →</a></p>
                </c:if>
            </div>
        </section>
        </c:if>
        </c:forEach>
        </c:if>

        <c:if test="${keyword==null && id_category!=null}">
        <c:forEach items="${lstCategory}" var="category">
         <c:if test="${category.id==id_category}">
            <section>
            <div class="container my-5">
                <header class="mb-4">
                    <div class="bv-section-head">
                        <h3>${category.name}</h3>
                        <span class="count">${totalRecipes} món</span>
                        <span class="rule"></span>
                    </div>
                </header>
                <form action="${pageContext.request.contextPath}/home" method="get" class="d-flex flex-wrap gap-2 align-items-center mb-4">
                    <c:if test="${not empty param.id_category}">
                        <input type="hidden" name="id_category" value="${param.id_category}" />
                    </c:if>
                    <c:if test="${not empty param.keyword}">
                        <input type="hidden" name="keyword" value="${param.keyword}" />
                    </c:if>
                    <c:if test="${not empty param.fav}">
                        <input type="hidden" name="fav" value="${param.fav}" />
                    </c:if>
                    <label class="form-label mb-0">Sắp xếp:</label>
                    <select name="sort" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="mac-dinh" ${(sort == 'mac-dinh' || empty sort) ? 'selected' : ''}>Mặc định</option>
                        <option value="ten-az" ${sort == 'ten-az' ? 'selected' : ''}>Tên A → Z</option>
                        <option value="ten-za" ${sort == 'ten-za' ? 'selected' : ''}>Tên Z → A</option>
                        <option value="nhanh-nhat" ${sort == 'nhanh-nhat' ? 'selected' : ''}>Nhanh nhất</option>
                        <option value="lau-nhat" ${sort == 'lau-nhat' ? 'selected' : ''}>Lâu nhất</option>
                        <option value="de-nhat" ${sort == 'de-nhat' ? 'selected' : ''}>Dễ nhất</option>
                        <option value="kho-nhat" ${sort == 'kho-nhat' ? 'selected' : ''}>Khó nhất</option>
                    </select>
                    <label class="form-label mb-0">Thời gian:</label>
                    <select name="maxTime" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="0" ${maxTime == 0 ? 'selected' : ''}>Mọi thời gian</option>
                        <option value="15" ${maxTime == 15 ? 'selected' : ''}>Dưới 15 phút</option>
                        <option value="30" ${maxTime == 30 ? 'selected' : ''}>Dưới 30 phút</option>
                        <option value="60" ${maxTime == 60 ? 'selected' : ''}>Dưới 60 phút</option>
                    </select>
                    <label class="form-label mb-0">Độ khó:</label>
                    <select name="difficulty" class="form-select w-auto" onchange="this.form.submit()">
                        <option value="" ${empty difficulty ? 'selected' : ''}>Mọi độ khó</option>
                        <option value="Dễ" ${difficulty == 'Dễ' ? 'selected' : ''}>Dễ</option>
                        <option value="Trung bình" ${difficulty == 'Trung bình' ? 'selected' : ''}>Trung bình</option>
                        <option value="Khó" ${difficulty == 'Khó' ? 'selected' : ''}>Khó</option>
                    </select>
                </form>
                <div class="row">
                    <c:forEach items="${lstRecipe}" var="recipe">
                      <c:if test="${category.id == recipe.id_category && recipe.status==true}">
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
                                <p class="card-text">${recipe.time} phút &bull; ${recipe.difficulty} &bull; ${recipe.servings} khẩu phần</p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}" class="btn btn-bepviet shadow-0 me-1">Xem công thức</a>
                                    <button type="button" class="btn btn-outline-danger shadow-0 fav-btn" data-fav="${recipe.id}" title="Lưu vào yêu thích">♥</button>
                                </div>
                            </div>
                        </div>
                    </div>
                      </c:if>
                    </c:forEach>
                </div>
                <c:if test="${totalPages > 1}">
                <nav aria-label="Phân trang" class="mt-4">
                    <ul class="pagination justify-content-center">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${currentPage - 1}">← Trước</a>
                        </li>
                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${i}">${i}</a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/home?${pageQuery}page=${currentPage + 1}">Sau →</a>
                        </li>
                    </ul>
                </nav>
                </c:if>
            </div>
        </section>
         </c:if>
        </c:forEach>
        </c:if>
        <!--recipes-->
