<%@ include file="partials/head.jspf" %><c:set var="activePage" value="dashboard"/><%@ include file="partials/nav.jspf" %>
<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3 mb-4">
    <div><h1 class="h2 mb-1">Faculty dashboard</h1><p class="text-body-secondary mb-0">Manage the internship programme from one place.</p></div>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/companies">Add company</a>
</div>
<div class="row g-3 mb-4">
    <div class="col-sm-6 col-lg-3"><div class="card h-100"><div class="card-body"><div class="text-body-secondary small">Partner companies</div><div class="display-6 fw-semibold mt-2">${companies.size()}</div><div class="small text-body-secondary">Registered accounts</div></div></div></div>
    <div class="col-sm-6 col-lg-3"><div class="card h-100"><div class="card-body"><div class="text-body-secondary small">Students</div><div class="display-6 fw-semibold mt-2">${students.size()}</div><div class="small text-body-secondary">In the directory</div></div></div></div>
    <div class="col-sm-6 col-lg-3"><div class="card h-100"><div class="card-body"><div class="text-body-secondary small">Internship listings</div><div class="display-6 fw-semibold mt-2">${internships.size()}</div><div class="small text-body-secondary">Published by partners</div></div></div></div>
    <div class="col-sm-6 col-lg-3"><div class="card h-100 border-primary"><div class="card-body"><div class="text-body-secondary small">Next task</div><div class="h4 mt-2 mb-2">Review progress</div><a class="small" href="${pageContext.request.contextPath}/progress">Open student progress →</a></div></div></div>
</div>
<div class="row g-4">
    <div class="col-lg-8"><section class="panel"><div class="d-flex justify-content-between align-items-center mb-3"><div><h2 class="h5 mb-1">Recent internship listings</h2><p class="text-body-secondary small mb-0">Latest opportunities currently in the system.</p></div><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/internships">View all</a></div>
        <div class="list-group list-group-flush"><c:forEach items="${internships}" var="item" begin="0" end="4"><div class="list-group-item px-0"><div class="d-flex justify-content-between align-items-center gap-3"><div><div class="fw-semibold">${item.title}</div><div class="small text-body-secondary">${item.company.name}</div></div><span class="badge ${item.active ? 'text-bg-success' : 'text-bg-secondary'}">${item.active ? 'Active' : 'Inactive'}</span></div></div></c:forEach><c:if test="${internships.size() == 0}"><div class="py-4 text-center text-body-secondary">No internship listings yet.</div></c:if></div>
    </section></div>
    <div class="col-lg-4"><section class="panel"><h2 class="h5 mb-1">Quick actions</h2><p class="small text-body-secondary mb-3">Common faculty tasks.</p><div class="d-grid gap-2"><a class="btn btn-outline-secondary text-start" href="${pageContext.request.contextPath}/students">Manage student accounts</a><a class="btn btn-outline-secondary text-start" href="${pageContext.request.contextPath}/companies">Manage companies</a><a class="btn btn-outline-secondary text-start" href="${pageContext.request.contextPath}/progress">Review diaries and grades</a></div></section></div>
</div>
<%@ include file="partials/foot.jspf" %>
