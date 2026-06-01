<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile — JobPortal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Job<span>Portal</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/jobs">Browse Jobs</a></li>
        <li><a href="${pageContext.request.contextPath}/seeker/dashboard">Dashboard</a></li>
        <li><a href="${pageContext.request.contextPath}/logout" class="btn-nav">Logout</a></li>
    </ul>
</nav>

<div class="container">
    <div class="form-container" style="max-width:650px;">
        <h2>My Profile</h2>
        <p style="text-align:center; color:#666; margin-top:-1rem;
                  margin-bottom:1.5rem; font-size:0.9rem;">
            Complete your profile to stand out to recruiters
        </p>

        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-error">${requestScope.error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/seeker/profile"
              method="post" enctype="multipart/form-data">

            <div class="form-group">
                <label for="fullName">Full Name *</label>
                <input type="text" id="fullName" name="fullName"
                       placeholder="e.g. Rahul Sharma"
                       value="${not empty profile ? profile.fullName : ''}"
                       required />
            </div>

            <div class="form-group">
                <label for="skills">Skills</label>
                <input type="text" id="skills" name="skills"
                       placeholder="e.g. Java, MySQL, HTML, CSS"
                       value="${not empty profile ? profile.skills : ''}" />
                <small style="color:#888; font-size:0.8rem;">
                    Separate skills with commas
                </small>
            </div>

            <div id="skillsPreview"
                 style="margin-top:-0.8rem; margin-bottom:1.2rem;
                        display:flex; flex-wrap:wrap; gap:0.5rem;"></div>

            <div class="form-group">
                <label for="experience">Experience & Education</label>
                <textarea id="experience" name="experience" rows="6"
                          placeholder="Tell recruiters about your background..."
                ><c:if test="${not empty profile}">${profile.experience}</c:if></textarea>
            </div>

            <div class="form-group">
                <label for="resume">Upload Resume</label>

                <c:if test="${not empty profile && not empty profile.resumeFilename}">
                    <div style="background:#e0f7e9; padding:0.8rem 1rem;
                                border-radius:8px; margin-bottom:0.8rem;
                                font-size:0.85rem; color:#27ae60;
                                border-left:4px solid #27ae60;">
                        ✅ Current resume: <strong>${profile.resumeFilename}</strong><br/>
                        <span style="color:#666;">Upload a new file to replace it</span>
                    </div>
                </c:if>

                <input type="file" id="resume" name="resume"
                       accept=".pdf,.doc,.docx"
                       style="border:2px dashed #e0e0e0; padding:1rem;
                              border-radius:8px; width:100%;
                              cursor:pointer; background:#fafafa;" />

                <div style="margin-top:0.5rem; padding:0.8rem; background:#f8f9fa;
                            border-radius:8px; font-size:0.82rem; color:#555;">
                    <strong>Requirements:</strong> PDF, DOC or DOCX only •
                    Min 10 KB • Max 5 MB
                </div>

                <div id="fileStatus" style="margin-top:0.5rem; font-size:0.85rem;"></div>
            </div>

            <div style="display:flex; gap:1rem;">
                <a href="${pageContext.request.contextPath}/seeker/dashboard"
                   class="btn btn-secondary" style="flex:1; text-align:center;">
                    Cancel
                </a>
                <button type="submit" id="submitBtn"
                        class="btn btn-primary" style="flex:2;">
                    Save Profile
                </button>
            </div>
        </form>
    </div>
</div>

<script>
    // Skills chips preview
    const skillsInput = document.getElementById('skills');
    const preview = document.getElementById('skillsPreview');
    function updatePreview() {
        const skills = skillsInput.value.split(',')
            .map(s => s.trim()).filter(s => s.length > 0);
        preview.innerHTML = skills.map(skill =>
            `<span style="background:#e94560;color:white;padding:0.3rem 0.8rem;
                          border-radius:20px;font-size:0.8rem;">${skill}</span>`
        ).join('');
    }
    skillsInput.addEventListener('input', updatePreview);
    updatePreview();

    // File validation
    const fileInput = document.getElementById('resume');
    const fileStatus = document.getElementById('fileStatus');
    const submitBtn = document.getElementById('submitBtn');

    fileInput.addEventListener('change', function() {
        const file = this.files[0];
        if (!file) { fileStatus.innerHTML = ''; return; }

        const ext = file.name.split('.').pop().toLowerCase();
        if (!['pdf','doc','docx'].includes(ext)) {
            fileStatus.innerHTML = '<span style="color:#c0392b;">Invalid type. Only PDF, DOC, DOCX allowed.</span>';
            submitBtn.disabled = true; return;
        }
        if (file.size < 10240) {
            fileStatus.innerHTML = '<span style="color:#c0392b;">File too small. Min 10 KB.</span>';
            submitBtn.disabled = true; return;
        }
        if (file.size > 5242880) {
            fileStatus.innerHTML = '<span style="color:#c0392b;">File too large. Max 5 MB.</span>';
            submitBtn.disabled = true; return;
        }
        fileStatus.innerHTML = '<span style="color:#27ae60;">File looks good!</span>';
        submitBtn.disabled = false;
    });
</script>

<footer>
    <p>&copy; 2024 JobPortal. Built with Java Servlets + JSP + MySQL.</p>
</footer>

</body>
</html>