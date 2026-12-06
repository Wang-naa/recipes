<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:include page="../inc/header.jsp" />
<jsp:include page="../inc/navbar.jsp" />

<!-- Form sua cong thuc: EditRecipeServlet setAttribute "recipe", "lstCategory",
     "ingredientsText", "stepsText", "title". Chi chu mon moi thay form nay. -->
<div class="container my-5" style="max-width: 760px;">
    <header class="mb-4">
        <div class="bv-section-head">
            <h3>Sửa công thức: ${recipe.name}</h3>
            <span class="rule"></span>
        </div>
        <p class="mt-2">Chỉ sửa những chỗ cần đổi, còn lại giữ nguyên. Lưu xong sẽ quay lại trang chi tiết món này.</p>
    </header>

    <c:if test="${not empty error_edit}">
        <div class="alert alert-danger">${error_edit}</div>
    </c:if>

    <form action="${pageContext.request.contextPath}/edit-recipe" method="post">
        <input type="hidden" name="id" value="${recipe.id}"/>
        <div class="mb-3">
            <label class="form-label">Tên món ăn *</label>
            <input type="text" class="form-control" name="name" value="${recipe.name}" placeholder="Ví dụ: Phở bò" required />
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label class="form-label">Danh mục</label>
                <select class="form-select" name="id_category">
                    <c:forEach items="${lstCategory}" var="category">
                        <option value="${category.id}" ${category.id == recipe.id_category ? 'selected' : ''}>${category.name}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-6 mb-3">
                <label class="form-label">Độ khó</label>
                <select class="form-select" name="difficulty">
                    <option value="Dễ" ${recipe.difficulty == 'Dễ' ? 'selected' : ''}>Dễ</option>
                    <option value="Trung bình" ${recipe.difficulty == 'Trung bình' ? 'selected' : ''}>Trung bình</option>
                    <option value="Khó" ${recipe.difficulty == 'Khó' ? 'selected' : ''}>Khó</option>
                </select>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6 mb-3">
                <label class="form-label">Thời gian (phút)</label>
                <input type="number" class="form-control" name="time" value="${recipe.time}" min="1" />
            </div>
            <div class="col-md-6 mb-3">
                <label class="form-label">Khẩu phần (người)</label>
                <input type="number" class="form-control" name="servings" value="${recipe.servings}" min="1" />
            </div>
        </div>
        <div class="mb-3">
            <label class="form-label">Link ảnh món ăn</label>
            <input type="text" class="form-control" name="image" value="${recipe.image}" placeholder="Dán link ảnh http... (để trống sẽ giữ ảnh cũ)" />
        </div>
        <div class="mb-3">
            <label class="form-label">Mô tả ngắn</label>
            <textarea class="form-control" name="description" rows="3" placeholder="Món này có gì đặc biệt?">${recipe.description}</textarea>
        </div>
        <div class="mb-3">
            <label class="form-label">Nguyên liệu</label>
            <textarea class="form-control" name="ingredients" rows="4" placeholder="Ví dụ: 500g thịt bò; 1 củ hành tây; 2 thìa nước mắm">${ingredientsText}</textarea>
            <div class="form-text">Mỗi nguyên liệu một dòng (hoặc cách nhau bằng dấu ;).</div>
        </div>
        <div class="mb-3">
            <label class="form-label">Các bước thực hiện</label>
            <textarea class="form-control" name="steps" rows="5" placeholder="Ví dụ: Luộc xương 30 phút; Cho bánh phở vào tô; Chan nước dùng">${stepsText}</textarea>
            <div class="form-text">Mỗi bước một dòng (hoặc cách nhau bằng dấu ;).</div>
        </div>
        <button type="submit" class="btn btn-bepviet px-4">Lưu thay đổi</button>
        <a href="${pageContext.request.contextPath}/recipe?id=${recipe.id}" class="btn btn-outline-light ms-2">Hủy</a>
    </form>
</div>

<jsp:include page="../inc/footer.jsp" />
