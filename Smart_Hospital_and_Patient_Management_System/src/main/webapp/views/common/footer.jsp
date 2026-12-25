<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
        </main>

        <footer class="app-footer">
            <span>&copy; 2026 OneVistaCare (OVC)</span>
            <span class="app-footer-sep"></span>
            <span>One Platform. Complete Care.</span>
        </footer>
    </div>
</div>

<script src="${ctx}/js/script.js"></script>
<c:if test="${not empty useValidation}">
    <script src="${ctx}/js/validation.js"></script>
</c:if>
<c:if test="${not empty useCharts}">
    <script src="${ctx}/js/charts.js"></script>
    <script src="${ctx}/js/dashboard.js"></script>
</c:if>
</body>
</html>
