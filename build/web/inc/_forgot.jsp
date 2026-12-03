<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<section class="vh-100">
  <div class="container-fluid h-custom">
    <div class="row d-flex justify-content-center align-items-center h-100">
      <div class="col-md-9 col-lg-6 col-xl-5">
        <img src="https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800&q=80&auto=format&fit=crop"
          class="img-fluid" alt="Món ăn ngon">
      </div>
      <div class="col-md-8 col-lg-6 col-xl-4 offset-xl-1">
        <form action="${pageContext.request.contextPath}/forgot-password" method="post">
            <h1 style="padding: 30px 0 30px 0">Quên mật khẩu</h1>
            <p class="text-muted">Nhập email và số điện thoại đã đăng ký để đặt lại mật khẩu mới.</p>

            <div class="link-danger">${error_forgot}</div>
            <c:remove var="error_forgot" scope="session"/>
          <!-- Email input -->
          <div data-mdb-input-init class="form-outline mb-4">
            <input type="email" name="email" class="form-control form-control-lg"
              placeholder="Nhập email đã đăng ký" />
          </div>

          <!-- Phone input -->
          <div data-mdb-input-init class="form-outline mb-4">
            <input type="text" name="phone" class="form-control form-control-lg"
              placeholder="Nhập số điện thoại đã đăng ký" />
          </div>

          <!-- New password input -->
          <div data-mdb-input-init class="form-outline mb-3">
            <input type="password" name="password" class="form-control form-control-lg"
              placeholder="Nhập mật khẩu mới (ít nhất 6 ký tự)" />
          </div>

          <!-- Re-password input -->
          <div data-mdb-input-init class="form-outline mb-3">
            <input type="password" name="repassword" class="form-control form-control-lg"
              placeholder="Nhập lại mật khẩu mới" />
          </div>

          <div class="text-center text-lg-start mt-4 pt-2">
            <button type="submit" data-mdb-button-init data-mdb-ripple-init class="btn btn-bepviet btn-lg"
              style="padding-left: 2.5rem; padding-right: 2.5rem;">Đặt lại mật khẩu</button>
            <p class="small fw-bold mt-2 pt-1 mb-0">Nhớ mật khẩu rồi? <a href="${pageContext.request.contextPath}/login"
                class="link-danger">Đăng nhập</a></p>
          </div>

        </form>
      </div>
    </div>
  </div>

</section>
