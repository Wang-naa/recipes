<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<!-- Footer -->
        <footer
                class="text-center text-lg-start text-white bv-footer"
                >
          <!-- Section: Social media -->
          <section
                   class="d-flex justify-content-between p-4"
                   style="background-color: #e07b39"
                   >
            <!-- Left -->
            <div class="me-5">
              <span>Kết nối với chúng tôi trên mạng xã hội:</span>
            </div>
            <!-- Left -->

            <!-- Right -->
            <div>
              <a href="" class="text-white me-4">
                <i class="fab fa-facebook-f"></i>
              </a>
              <a href="" class="text-white me-4">
                <i class="fab fa-twitter"></i>
              </a>
              <a href="" class="text-white me-4">
                <i class="fab fa-google"></i>
              </a>
              <a href="" class="text-white me-4">
                <i class="fab fa-instagram"></i>
              </a>
              <a href="" class="text-white me-4">
                <i class="fab fa-linkedin"></i>
              </a>
              <a href="" class="text-white me-4">
                <i class="fab fa-github"></i>
              </a>
            </div>
            <!-- Right -->
          </section>
          <!-- Section: Social media -->

          <!-- Section: Links  -->
          <section class="">
            <div class="container text-center text-md-start mt-5">
              <!-- Grid row -->
              <div class="row mt-3">
                <!-- Grid column -->
                <div class="col-md-3 col-lg-4 col-xl-3 mx-auto mb-4">
                  <!-- Content -->
                  <h6 class="text-uppercase fw-bold">Công thức nấu ăn</h6>
                  <hr
                      class="mb-4 mt-0 d-inline-block mx-auto"
                      style="width: 60px; background-color: #e07b39; height: 2px"
                      />
                  <p>
                    Nơi chia sẻ các công thức món Việt ngon, dễ nấu,
                    nguyên liệu gần gũi cho bữa cơm gia đình mỗi ngày.
                  </p>
                </div>
                <!-- Grid column -->

                <!-- Grid column -->
                <div class="col-md-2 col-lg-2 col-xl-2 mx-auto mb-4">
                  <!-- Links -->
                  <h6 class="text-uppercase fw-bold">Danh mục</h6>
                  <hr
                      class="mb-4 mt-0 d-inline-block mx-auto"
                      style="width: 60px; background-color: #e07b39; height: 2px"
                      />
                  <p>
                    <a href="${pageContext.request.contextPath}/home?id_category=1" class="text-white">Món chính</a>
                  </p>
                  <p>
                    <a href="${pageContext.request.contextPath}/home?id_category=2" class="text-white">Món chay</a>
                  </p>
                  <p>
                    <a href="${pageContext.request.contextPath}/home?id_category=3" class="text-white">Tráng miệng</a>
                  </p>
                  <p>
                    <a href="${pageContext.request.contextPath}/home?id_category=4" class="text-white">Đồ uống</a>
                  </p>
                  <p>
                    <a href="${pageContext.request.contextPath}/home?id_category=5" class="text-white">Món ăn vặt</a>
                  </p>
                </div>
                <!-- Grid column -->

                <!-- Grid column -->
                <div class="col-md-3 col-lg-2 col-xl-2 mx-auto mb-4">
                  <!-- Links -->
                  <h6 class="text-uppercase fw-bold">Liên kết hữu ích</h6>
                  <hr
                      class="mb-4 mt-0 d-inline-block mx-auto"
                      style="width: 60px; background-color: #e07b39; height: 2px"
                      />
                  <p>
                    <a href="${pageContext.request.contextPath}/home" class="text-white">Trang chủ</a>
                  </p>
                  <p>
                    <a href="${pageContext.request.contextPath}/login" class="text-white">Đăng nhập</a>
                  </p>
                  <p>
                    <a href="#!" class="text-white">Món yêu thích</a>
                  </p>
                  <p>
                    <a href="#!" class="text-white">Trợ giúp</a>
                  </p>
                </div>
                <!-- Grid column -->

                <!-- Grid column -->
                <div class="col-md-4 col-lg-3 col-xl-3 mx-auto mb-md-0 mb-4">
                  <!-- Links -->
                  <h6 class="text-uppercase fw-bold">Liên hệ</h6>
                  <hr
                      class="mb-4 mt-0 d-inline-block mx-auto"
                      style="width: 60px; background-color: #e07b39; height: 2px"
                      />
                  <p><i class="fas fa-home mr-3"></i> Việt Nam</p>
                  <p><i class="fas fa-envelope mr-3"></i> admin@recipes.vn</p>
                  <p><i class="fas fa-phone mr-3"></i> +84 900 000 000</p>
                </div>
                <!-- Grid column -->
              </div>
              <!-- Grid row -->
            </div>
          </section>
          <!-- Section: Links  -->

          <!-- Copyright -->
          <div
               class="text-center p-3"
               style="background-color: rgba(0, 0, 0, 0.2)"
               >
            © 2026 Công thức nấu ăn
          </div>
          <!-- Copyright -->
        </footer>
        <!-- Footer -->

        <!-- Toast thong bao yeu thich -->
        <div class="toast-container position-fixed bottom-0 end-0 p-3">
          <div id="favToast" class="toast bv-toast" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="toast-header">
              <strong class="me-auto">🍲 Bếp Việt</strong>
              <button type="button" class="btn-close btn-close-white" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
            <div class="toast-body" id="favToastBody"></div>
          </div>
        </div>
        <script>
          // Mon yeu thich luu tren trinh duyet (localStorage), rieng theo tai khoan dang nhap.
          // Truoc day dung 1 khoa chung "bepviet_favs" nen ai cung thay cung 1 so luong.
          (function () {
            var favLink = document.getElementById('favLink');
            var userId = favLink ? (favLink.getAttribute('data-user-id') || '') : '';
            var KEY = 'bepviet_favs_' + (userId ? userId : 'guest');
            var LEGACY_KEY = 'bepviet_favs';
            function loadFavs() {
              try {
                var favs = JSON.parse(localStorage.getItem(KEY));
                if (favs) return favs;
                // Chuyen 1 lan tu khoa cu (chung cho moi nguoi) sang khoa rieng cua tai khoan.
                var legacy = JSON.parse(localStorage.getItem(LEGACY_KEY)) || [];
                if (legacy.length > 0) {
                  try { localStorage.setItem(KEY, JSON.stringify(legacy)); } catch (e) {}
                  try { localStorage.removeItem(LEGACY_KEY); } catch (e) {}
                  return legacy;
                }
                return [];
              } catch (e) { return []; }
            }
            function saveFavs(favs) {
              try { localStorage.setItem(KEY, JSON.stringify(favs)); } catch (e) {}
            }
            function showToast(msg) {
              var body = document.getElementById('favToastBody');
              var toastEl = document.getElementById('favToast');
              if (!body || !toastEl || !window.bootstrap) return;
              body.textContent = msg;
              new bootstrap.Toast(toastEl).show();
            }
            function refreshFavUI() {
              var favs = loadFavs();
              var count = document.getElementById('favCount');
              if (count) count.textContent = favs.length;
              document.querySelectorAll('[data-fav]').forEach(function (btn) {
                var saved = favs.indexOf(btn.getAttribute('data-fav')) !== -1;
                btn.classList.toggle('active', saved);
                if (btn.textContent.indexOf('Lưu') !== -1) {
                  btn.textContent = saved ? '♥ Đã lưu vào yêu thích' : '♥ Lưu vào yêu thích';
                }
              });
            }
            document.querySelectorAll('[data-fav]').forEach(function (btn) {
              btn.addEventListener('click', function () {
                var favs = loadFavs();
                var id = btn.getAttribute('data-fav');
                var i = favs.indexOf(id);
                if (i === -1) { favs.push(id); showToast('Đã lưu món vào yêu thích ♥'); }
                else { favs.splice(i, 1); showToast('Đã bỏ lưu món này.'); }
                saveFavs(favs);
                refreshFavUI();
              });
            });
            if (favLink) {
              favLink.addEventListener('click', function (e) {
                e.preventDefault();
                var favs = loadFavs();
                if (favs.length === 0) {
                  showToast('Bạn chưa lưu món nào. Bấm ♥ ở món ăn để lưu lại nhé!');
                  return;
                }
                // Mo danh sach mon yeu thich: HomeServlet doc tham so "fav"
                // (danh sach id cach nhau boi dau phay) roi hien trong che do favOnly.
                var ctx = favLink.getAttribute('data-context') || '';
                window.location.href = ctx + '/home?fav=' + encodeURIComponent(favs.join(','));
              });
            }
            refreshFavUI();
          })();
        </script>

        <!-- Chatbot tro ly Bep Viet (hien tren moi trang) -->
        <button id="chatFab" class="bv-chat-fab" type="button" title="Trợ lý Bếp Việt">💬</button>
        <div id="chatPanel" class="bv-chat-panel" style="display:none;">
            <div class="bv-chat-head">
                <strong>Trợ lý Bếp Việt</strong>
                <button id="chatClose" type="button" class="bv-chat-close" aria-label="Đóng">✕</button>
            </div>
            <div id="chatBody" class="bv-chat-body">
                <div class="bv-chat-msg bv-chat-bot">Xin chào! Mình là trợ lý Bếp Việt. Bạn muốn tìm món gì? Thử hỏi 'món chay', 'phở bò' hoặc 'gợi ý món ngon' nhé.</div>
            </div>
            <div class="bv-chat-input">
                <input id="chatText" type="text" placeholder="Nhập câu hỏi..." autocomplete="off"/>
                <button id="chatSend" type="button">Gửi</button>
            </div>
        </div>
        <script>
          // Chatbot: gui tin nhan sang ChatbotServlet (/chatbot) bang fetch, hien cau tra loi.
          (function () {
            var fab = document.getElementById('chatFab');
            var panel = document.getElementById('chatPanel');
            var body = document.getElementById('chatBody');
            var input = document.getElementById('chatText');
            var sendBtn = document.getElementById('chatSend');
            var closeBtn = document.getElementById('chatClose');
            var ctx = '${pageContext.request.contextPath}';
            function toggle() {
              var open = panel.style.display === 'none';
              panel.style.display = open ? 'flex' : 'none';
              if (open) input.focus();
            }
            fab.addEventListener('click', toggle);
            closeBtn.addEventListener('click', toggle);
            function addMsg(html, cls) {
              var d = document.createElement('div');
              d.className = 'bv-chat-msg ' + cls;
              d.innerHTML = html;
              body.appendChild(d);
              body.scrollTop = body.scrollHeight;
            }
            function escapeHtml(s) {
              return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
            }
            function sendMsg() {
              var text = input.value.trim();
              if (!text) return;
              addMsg(escapeHtml(text), 'bv-chat-user');
              input.value = '';
              var typing = document.createElement('div');
              typing.className = 'bv-chat-msg bv-chat-bot';
              typing.textContent = 'Đang trả lời...';
              body.appendChild(typing);
              body.scrollTop = body.scrollHeight;
              fetch(ctx + '/chatbot', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: 'message=' + encodeURIComponent(text)
              })
              .then(function (r) { return r.json(); })
              .then(function (data) { typing.remove(); addMsg(data.reply, 'bv-chat-bot'); })
              .catch(function () { typing.remove(); addMsg('Mất kết nối, bạn thử lại nhé.', 'bv-chat-bot'); });
            }
            sendBtn.addEventListener('click', sendMsg);
            input.addEventListener('keydown', function (e) { if (e.key === 'Enter') sendMsg(); });
          })();
        </script>

    </body>
</html>
