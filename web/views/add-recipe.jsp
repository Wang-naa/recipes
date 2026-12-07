<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="../inc/header.jsp" />
<jsp:include page="../inc/navbar.jsp" />

<!-- Form them cong thuc: AddRecipeServlet setAttribute "lstCategory", "title" -->
<div class="container my-5" style="max-width: 760px;">
    <header class="mb-4">
        <div class="bv-section-head">
            <h3>Thêm công thức mới</h3>
            <span class="rule"></span>
        </div>
        <p class="mt-2">Chia sẻ món ăn của bạn với mọi người. Món mới sẽ hiện ngay trên trang chủ.</p>
    </header>

    <c:if test="${not empty error_add}">
        <div class="alert alert-danger">${error_add}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/add-recipe" method="post" enctype="multipart/form-data">
        <div class="mb-3">
            <label class="form-label">Tên món ăn *</label>
            <input type="text" class="form-control" name="name" placeholder="Ví dụ: Phở bò" required />
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label class="form-label">Danh mục</label>
                <select class="form-select" name="id_category">
                    <c:forEach items="${lstCategory}" var="category">
                        <option value="${category.id}">${category.name}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-6 mb-3">
                <label class="form-label">Độ khó</label>
                <select class="form-select" name="difficulty">
                    <option value="Dễ" selected>Dễ</option>
                    <option value="Trung bình">Trung bình</option>
                    <option value="Khó">Khó</option>
                </select>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label class="form-label">Thời gian (phút)</label>
                <input type="number" class="form-control" name="time" value="30" min="1" />
            </div>
            <div class="col-md-6 mb-3">
                <label class="form-label">Khẩu phần (người)</label>
                <input type="number" class="form-control" name="servings" value="2" min="1" />
            </div>
        </div>
        <div class="mb-3">
            <label class="form-label">Ảnh món ăn</label>
            <input type="file" class="form-control" name="imageFile" accept="image/*" />
            <div class="form-text">Chọn ảnh từ máy (JPG/PNG/GIF... đều được, web tự đổi sang WebP; để trống sẽ dùng ảnh mặc định).</div>
        </div>
        <div class="mb-3">
            <label class="form-label">Mô tả ngắn</label>
            <textarea class="form-control" name="description" rows="3" placeholder="Món này có gì đặc biệt?"></textarea>
        </div>
        <div class="mb-3">
            <label class="form-label">Nguyên liệu</label>
            <textarea class="form-control" name="ingredients" rows="4" placeholder="Ví dụ: 500g thịt bò; 1 củ hành tây; 2 thìa nước mắm"></textarea>
            <div class="form-text">Mỗi nguyên liệu một dòng (hoặc cách nhau bằng dấu ;).</div>
        </div>
        <div class="mb-3">
            <label class="form-label">Các bước thực hiện</label>
            <textarea class="form-control" name="steps" rows="5" placeholder="Ví dụ: Luộc xương 30 phút; Cho bánh phở vào tô; Chan nước dùng"></textarea>
            <div class="form-text">Mỗi bước một dòng (hoặc cách nhau bằng dấu ;).</div>
        </div>
        <button type="submit" class="btn btn-bepviet px-4">Đăng công thức</button>
        <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light ms-2">Hủy</a>
    </form>
</div>

<jsp:include page="../inc/footer.jsp" />
