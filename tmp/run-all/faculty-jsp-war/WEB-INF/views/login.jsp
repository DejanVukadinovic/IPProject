<%@ include file="partials/head.jspf" %><c:set var="isLogin" value="true"/>
<main class="login-page d-flex align-items-center py-5">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-sm-10 col-md-8 col-lg-5 col-xl-4">
                <div class="text-center mb-4">
                    <div class="login-logo mx-auto mb-3">P</div>
                    <h1 class="h3 mb-1">PraksaBL</h1>
                    <p class="text-body-secondary mb-0">Faculty internship portal</p>
                </div>
                <section class="card shadow-sm">
                    <div class="card-body p-4 p-md-5">
                        <h2 class="h4 mb-1">Sign in</h2>
                        <p class="text-body-secondary small mb-4">Use your faculty account to continue.</p>
                        <c:if test="${expired}"><div class="alert alert-warning small">Your session expired. Please sign in again.</div></c:if>
                        <c:if test="${not empty error}"><div class="alert alert-danger small">${error}</div></c:if>
                        <form method="post">
                            <div class="mb-3"><label class="form-label" for="email">Email address</label><input class="form-control" id="email" type="email" name="email" value="${email}" autocomplete="email" required autofocus></div>
                            <div class="mb-4"><label class="form-label" for="password">Password</label><input class="form-control" id="password" type="password" name="password" autocomplete="current-password" required></div>
                            <button class="btn btn-primary w-100">Sign in</button>
                        </form>
                    </div>
                </section>
                <p class="small text-body-secondary text-center mt-3 mb-0">Faculty coordination · Internship platform</p>
            </div>
        </div>
    </div>
</main>
<%@ include file="partials/foot.jspf" %>
