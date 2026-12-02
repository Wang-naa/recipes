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
                        <span class="count">${fn:length(lstRecipe)} món</span>
                        <span class="rule"></span>
                    </div>
                </header>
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
                        <span class="count">Tìm thấy ${fn:length(lstRecipe)} công thức</span>
                        <span class="rule"></span>
                    </div>
                </header>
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
            </div>
        </section>
        </c:if>

        <c:if test="${keyword==null && id_category==null && favOnly!=true}">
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
                        <span class="rule"></span>
                    </div>
                </header>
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
            </div>
        </section>
         </c:if>
        </c:forEach>
        </c:if>
        <!--recipes-->
