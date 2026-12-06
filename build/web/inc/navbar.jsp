<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<nav class="navbar navbar-expand-lg navbar-dark bv-navbar">
            <div class="container">
                <a class="navbar-brand d-flex align-items-center gap-2" href="${pageContext.request.contextPath}/home">
                    <span class="bv-logo-dot">🍲</span>
                    <span>
                        <span class="d-block fw-bold" style="color: var(--bepviet); font-size: 1.4rem; line-height: 1.1;">Bếp Việt</span>
                        <span class="d-block bv-brand-sub">CÔNG THỨC NẤU ĂN</span>
                    </span>
                </a>
              <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
              </button>
              <div class="collapse navbar-collapse" id="navbarSupportedContent">
                <ul class="navbar-nav mx-auto mb-2 mb-lg-0">
                  <li class="nav-item">
                    <a class="nav-link ${id_category==null && keyword==null ? 'active' : ''}" aria-current="page" href="${pageContext.request.contextPath}/home">Trang chủ</a>
                  </li>
                  <c:forEach items="${lstCategory}" var="category">
                  <li class="nav-item">
                    <a class="nav-link ${id_category==category.id ? 'active' : ''}" href="${pageContext.request.contextPath}/home?id_category=${category.id}">${category.name}</a>
                  </li>
                  </c:forEach>
                </ul>
                <div class="d-flex align-items-center gap-2">
                  <a href="#" id="favLink" data-context="${pageContext.request.contextPath}" data-user-id="${user.id}" class="nav-link" title="Món yêu thích">
                      <img src="${pageContext.request.contextPath}/assets/icon/heart.png" width="25" height="25" alt="Yêu thích"/>
                      <i id="favCount" style="font-style: normal;">0</i>
                  </a>
                  <c:if test="${user==null}">
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-bepviet rounded-pill px-3">Đăng nhập</a>
                  </c:if>
                  <c:if test="${user!=null}">
                    <a href="${pageContext.request.contextPath}/add-recipe" class="btn btn-bepviet rounded-pill px-3">+ Thêm công thức</a>
                    <div class="dropdown">
                      <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                        Chào ${username}
                      </a>
                      <ul class="dropdown-menu dropdown-menu-end">
                          <li><a class="dropdown-item" href="${pageContext.request.contextPath}/my-recipes">Món của tôi</a></li>
                          <c:if test="${user.role == 'admin'}">
                          <li><a class="dropdown-item" href="${pageContext.request.contextPath}/admin">Quản trị</a></li>
                          </c:if>
                          <li><a class="dropdown-item" href="${pageContext.request.contextPath}/logout">Đăng xuất</a></li>
                      </ul>
                    </div>
                  </c:if>
                </div>
              </div>
            </div>
          </nav>
          <div class="bv-search">
            <div class="container py-3">
              <form class="d-flex gap-2" role="search" action="${pageContext.request.contextPath}/home" method="get">
                <input class="form-control" type="search" name="keyword" value="${keyword}" placeholder="Tìm món ăn, nguyên liệu... (ví dụ: phở, đậu hũ)" aria-label="Search"/>
                <button class="btn btn-bv-search" type="submit">Tìm</button>
              </form>
            </div>
          </div>
