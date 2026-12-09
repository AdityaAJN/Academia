import { useState } from "react";
import {
  LayoutDashboard, Briefcase, GraduationCap, Building2,
  ChartNoAxesCombined, Bell, FileText, User, Settings, LogOut,
  Search, CheckCircle2, Clock, Plus, Sparkles, MapPin, DollarSign,
  Award, BookOpen, Filter, Users, Calendar, ArrowUpRight, Trash2
} from "lucide-react";

const initialJobs = [
  {
    id: 1,
    title: "Frontend Developer Intern",
    company: "Tech Solutions",
    location: "Pune",
    type: "Remote / Hybrid",
    stipend: "₹18,000/mo",
    match: 92,
    skills: ["React", "JavaScript", "CSS", "Git"],
    posted: "2 days ago"
  },
  {
    id: 2,
    title: "Java Backend Intern",
    company: "CodeWorks",
    location: "Remote",
    type: "Full-time",
    stipend: "₹20,000/mo",
    match: 84,
    skills: ["Java", "Spring Boot", "SQL", "REST APIs"],
    posted: "3 days ago"
  },
  {
    id: 3,
    title: "Data Analyst Intern",
    company: "Analytics Hub",
    location: "Mumbai",
    type: "On-site",
    stipend: "₹15,000/mo",
    match: 76,
    skills: ["Python", "SQL", "Power BI", "Excel"],
    posted: "5 days ago"
  },
  {
    id: 4,
    title: "UI/UX Design Intern",
    company: "PixelCraft Studio",
    location: "Bangalore",
    type: "Hybrid",
    stipend: "₹16,000/mo",
    match: 88,
    skills: ["Figma", "Wireframing", "Prototyping"],
    posted: "1 week ago"
  }
];

const initialStudents = [
  { id: 101, name: "Aarav Sharma", branch: "CSE", cgpa: "8.9", skills: ["React", "Node.js", "Python"], status: "Placed", company: "Tech Solutions" },
  { id: 102, name: "Priya Patel", branch: "IT", cgpa: "9.2", skills: ["Java", "Spring Boot", "AWS"], status: "Shortlisted", company: "CodeWorks" },
  { id: 103, name: "Rohan Verma", branch: "ENTC", cgpa: "8.1", skills: ["Python", "SQL", "Tableau"], status: "Interviewing", company: "Analytics Hub" },
  { id: 104, name: "Sneha Kulkarni", branch: "CSE", cgpa: "8.6", skills: ["React", "Figma", "TypeScript"], status: "Eligible", company: "—" }
];

const initialDrives = [
  { id: 1, company: "Tech Solutions", role: "SDE Intern", date: "18 Dec 2026", applicants: 142, status: "Upcoming" },
  { id: 2, company: "CodeWorks", role: "Java Developer", date: "22 Dec 2026", applicants: 98, status: "Upcoming" },
  { id: 3, company: "Analytics Hub", role: "Data Analyst", date: "10 Dec 2026", applicants: 115, status: "Completed" }
];

const menuItems = {
  Student: ["Dashboard", "My Profile", "Skill Gap Analysis", "Internships", "Applications"],
  TPO: ["Dashboard", "Manage Students", "Companies", "Placement Drives", "Analytics"],
  Recruiter: ["Dashboard", "Post Opportunity", "Candidates", "Shortlisted", "Offers"],
};

function Login({ onLogin }) {
  const [role, setRole] = useState("Student");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);

  function submit(e) {
    e.preventDefault();
    onLogin(role, email || `${role.toLowerCase()}@academia.edu`);
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-brand">
          <div className="brand-icon">A</div>
          <h2>Academia<span>Connect</span></h2>
        </div>

        <div className="login-heading">
          <h1>Welcome Back!</h1>
          <p>Sign in to access your collaboration portal.</p>
        </div>

        <form onSubmit={submit}>
          <label>Select Your Role</label>
          <div className="role-pills">
            {["Student", "TPO", "Recruiter"].map(r => (
              <button
                type="button"
                key={r}
                className={`role-pill ${role === r ? "active" : ""}`}
                onClick={() => setRole(r)}
              >
                {r}
              </button>
            ))}
          </div>

          <label>Email Address</label>
          <input
            type="email"
            placeholder={`e.g. ${role.toLowerCase()}@college.edu`}
            value={email}
            onChange={e => setEmail(e.target.value)}
            required
          />

          <label>Password</label>
          <div className="password-box">
            <input
              type={showPassword ? "text" : "password"}
              placeholder="Enter your password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              required
            />
            <button type="button" onClick={() => setShowPassword(!showPassword)}>
              {showPassword ? "Hide" : "Show"}
            </button>
          </div>

          <div className="login-options">
            <label className="remember">
              <input type="checkbox" defaultChecked /> Remember me
            </label>
            <span>Forgot password?</span>
          </div>

          <button className="login-btn" type="submit">
            Sign In as {role} →
          </button>
        </form>

        <p className="login-footer">
          Academia–Industry Collaboration Portal
        </p>
      </div>
    </div>
  );
}

function Dashboard({ initialRole, userEmail, onLogout }) {
  const [role, setRole] = useState(initialRole);
  const [active, setActive] = useState("Dashboard");
  const [jobs, setJobs] = useState(initialJobs);
  const [applied, setApplied] = useState([
    { id: 1, title: "Frontend Developer Intern", company: "Tech Solutions", status: "Under Review", date: "05 Dec 2026" }
  ]);
  const [searchQuery, setSearchQuery] = useState("");
  const [locationFilter, setLocationFilter] = useState("All");
  const [showNotifs, setShowNotifs] = useState(false);

  // Student Profile State
  const [profile, setProfile] = useState({
    name: "Aarav Sharma",
    branch: "Computer Science & Engineering",
    year: "Final Year (B.Tech)",
    cgpa: "8.9",
    skills: ["React", "JavaScript", "CSS", "Python", "Git"],
    newSkill: ""
  });

  // Recruiter Post Opportunity State
  const [newJob, setNewJob] = useState({
    title: "",
    company: "InnovateTech Corp",
    location: "Remote",
    stipend: "₹20,000/mo",
    skills: ""
  });

  // Candidate Shortlist State
  const [candidates, setCandidates] = useState(initialStudents);

  const icons = [LayoutDashboard, User, ChartNoAxesCombined, Briefcase, FileText];

  const handleApply = (job) => {
    if (!applied.some(a => a.id === job.id)) {
      setApplied([
        ...applied,
        { id: job.id, title: job.title, company: job.company, status: "Applied", date: "07 Dec 2026" }
      ]);
    }
  };

  const handleAddSkill = (e) => {
    e.preventDefault();
    if (profile.newSkill.trim() && !profile.skills.includes(profile.newSkill.trim())) {
      setProfile({
        ...profile,
        skills: [...profile.skills, profile.newSkill.trim()],
        newSkill: ""
      });
    }
  };

  const handleRemoveSkill = (skillToRemove) => {
    setProfile({
      ...profile,
      skills: profile.skills.filter(s => s !== skillToRemove)
    });
  };

  const handleCreateJob = (e) => {
    e.preventDefault();
    if (!newJob.title.trim()) return;
    const created = {
      id: Date.now(),
      title: newJob.title,
      company: newJob.company,
      location: newJob.location,
      type: "Internship",
      stipend: newJob.stipend,
      match: 90,
      skills: newJob.skills.split(",").map(s => s.trim()).filter(Boolean),
      posted: "Just now"
    };
    setJobs([created, ...jobs]);
    setNewJob({ title: "", company: "InnovateTech Corp", location: "Remote", stipend: "₹20,000/mo", skills: "" });
    setActive("Dashboard");
  };

  const toggleCandidateStatus = (id, nextStatus) => {
    setCandidates(candidates.map(c => c.id === id ? { ...c, status: nextStatus } : c));
  };

  const filteredJobs = jobs.filter(job => {
    const matchesSearch =
      job.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      job.company.toLowerCase().includes(searchQuery.toLowerCase()) ||
      job.skills.some(s => s.toLowerCase().includes(searchQuery.toLowerCase()));
    const matchesLocation = locationFilter === "All" || job.location.includes(locationFilter);
    return matchesSearch && matchesLocation;
  });

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-icon small">A</div>
          <h2 className="logo">Academia<span>Connect</span></h2>
        </div>

        <div className="role-label">SWITCH PORTAL VIEW</div>
        <select
          value={role}
          onChange={e => {
            setRole(e.target.value);
            setActive("Dashboard");
          }}
        >
          <option>Student</option>
          <option>TPO</option>
          <option>Recruiter</option>
        </select>

        <p className="nav-label">MAIN MENU</p>

        {menuItems[role].map((item, i) => {
          const Icon = icons[i] || Settings;
          return (
            <button
              key={item}
              className={`nav-item ${active === item ? "selected" : ""}`}
              onClick={() => setActive(item)}
            >
              <Icon size={18} />
              <span>{item}</span>
            </button>
          );
        })}

        <div className="sidebar-user">
          <div className="avatar">{role[0]}</div>
          <div className="user-meta">
            <strong>{role === "Student" ? profile.name : `${role} Admin`}</strong>
            <small>{userEmail}</small>
          </div>
        </div>

        <button className="logout-btn" onClick={onLogout}>
          <LogOut size={18} /> Logout
        </button>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <h2>{active}</h2>
            <p>Academia–Industry Collaboration & Placement Workspace</p>
          </div>

          <div className="top-actions">
            <div className="notif-wrapper">
              <button className="icon-btn" onClick={() => setShowNotifs(!showNotifs)}>
                <Bell size={20} />
                <span className="notif-dot"></span>
              </button>
              {showNotifs && (
                <div className="notif-dropdown">
                  <h4>Notifications</h4>
                  <div className="notif-item">
                    <Sparkles size={16} />
                    <div>
                      <p>New 92% match internship posted by Tech Solutions</p>
                      <span>10 mins ago</span>
                    </div>
                  </div>
                  <div className="notif-item">
                    <CheckCircle2 size={16} />
                    <div>
                      <p>Your profile completion reached 85%</p>
                      <span>2 hours ago</span>
                    </div>
                  </div>
                </div>
              )}
            </div>
            <div className="avatar">{role[0]}</div>
            <span className="role-badge">{role}</span>
          </div>
        </header>

        <section className="content">
          {/* BANNER */}
          <div className="welcome">
            <div>
              <span className="welcome-tag">{role} Workspace</span>
              <h1>
                {role === "Student"
                  ? `Welcome back, ${profile.name.split(" ")[0]}!`
                  : `${role} Control Center`}
              </h1>
              <p>Bridge academic skills with real-world industry opportunities.</p>
            </div>
            <GraduationCap size={56} className="welcome-icon" />
          </div>

          {/* ================= DASHBOARD VIEW ================= */}
          {active === "Dashboard" && (
            <>
              <div className="stats">
                {(role === "Student"
                  ? [
                      ["Available Internships", String(jobs.length), "+4 this week"],
                      ["Applications Sent", String(applied.length).padStart(2, "0"), "Active tracking"],
                      ["Avg. Skill Match", "86%", "Top 15% cohort"],
                      ["Profile Strength", "85%", "Ready for drives"],
                    ]
                  : role === "TPO"
                  ? [
                      ["Total Students", "520", "94% verified"],
                      ["Partner Companies", "32", "+5 onboarded"],
                      ["Placement Drives", "18", "3 active now"],
                      ["Students Placed", "340", "65.3% placed"],
                    ]
                  : [
                      ["Active Roles", String(jobs.length), "Live listings"],
                      ["Total Applicants", "240", "+38 today"],
                      ["Shortlisted", String(candidates.filter(c => c.status === "Shortlisted").length), "In interview stage"],
                      ["Offers Released", "18", "89% acceptance"],
                    ]
                ).map(([label, value, sub]) => (
                  <div className="stat-card" key={label}>
                    <p>{label}</p>
                    <h2>{value}</h2>
                    <span>{sub}</span>
                  </div>
                ))}
              </div>

              {role === "Student" && (
                <>
                  <div className="section-header">
                    <h2 className="section-title">Recommended Opportunities</h2>
                    <button className="link-btn" onClick={() => setActive("Internships")}>
                      View All <ArrowUpRight size={16} />
                    </button>
                  </div>
                  <div className="job-list">
                    {jobs.slice(0, 3).map(job => {
                      const isApplied = applied.some(a => a.id === job.id);
                      return (
                        <div className="job-card" key={job.id}>
                          <div className="job-icon"><Building2 size={22} /></div>
                          <div className="job-info">
                            <div className="job-title-row">
                              <h3>{job.title}</h3>
                              <span className="match">{job.match}% skill match</span>
                            </div>
                            <p>{job.company} · {job.location} · {job.stipend}</p>
                            <div className="skill-tags">
                              {job.skills.map(s => <span key={s} className="tag">{s}</span>)}
                            </div>
                          </div>
                          <button
                            className={`primary-btn ${isApplied ? "applied" : ""}`}
                            disabled={isApplied}
                            onClick={() => handleApply(job)}
                          >
                            {isApplied ? "✓ Applied" : "Apply Now"}
                          </button>
                        </div>
                      );
                    })}
                  </div>
                </>
              )}

              {role === "TPO" && (
                <div className="panel">
                  <div className="section-header">
                    <h3>Upcoming Placement Drives</h3>
                    <button className="primary-btn" onClick={() => setActive("Placement Drives")}>
                      Manage Drives
                    </button>
                  </div>
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Company</th>
                          <th>Role</th>
                          <th>Drive Date</th>
                          <th>Applicants</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {initialDrives.map(d => (
                          <tr key={d.id}>
                            <td><strong>{d.company}</strong></td>
                            <td>{d.role}</td>
                            <td>{d.date}</td>
                            <td>{d.applicants}</td>
                            <td><span className={`badge ${d.status.toLowerCase()}`}>{d.status}</span></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {role === "Recruiter" && (
                <div className="panel">
                  <div className="section-header">
                    <h3>Recent Candidate Pipeline</h3>
                    <button className="primary-btn" onClick={() => setActive("Post Opportunity")}>
                      + Post New Role
                    </button>
                  </div>
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Candidate</th>
                          <th>Branch & CGPA</th>
                          <th>Top Skills</th>
                          <th>Status</th>
                          <th>Action</th>
                        </tr>
                      </thead>
                      <tbody>
                        {candidates.map(c => (
                          <tr key={c.id}>
                            <td><strong>{c.name}</strong></td>
                            <td>{c.branch} · {c.cgpa} CGPA</td>
                            <td>
                              <div className="skill-tags">
                                {c.skills.map(s => <span key={s} className="tag">{s}</span>)}
                              </div>
                            </td>
                            <td><span className={`badge ${c.status.toLowerCase()}`}>{c.status}</span></td>
                            <td>
                              <button
                                className="small-btn"
                                onClick={() => toggleCandidateStatus(c.id, "Shortlisted")}
                              >
                                Shortlist
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}
            </>
          )}

          {/* ================= STUDENT: MY PROFILE ================= */}
          {active === "My Profile" && (
            <div className="grid-2">
              <div className="panel">
                <h3>Academic Details</h3>
                <div className="form-group">
                  <label>Full Name</label>
                  <input
                    value={profile.name}
                    onChange={e => setProfile({ ...profile, name: e.target.value })}
                  />
                </div>
                <div className="form-group">
                  <label>Department / Branch</label>
                  <input
                    value={profile.branch}
                    onChange={e => setProfile({ ...profile, branch: e.target.value })}
                  />
                </div>
                <div className="form-row">
                  <div className="form-group">
                    <label>Academic Year</label>
                    <input
                      value={profile.year}
                      onChange={e => setProfile({ ...profile, year: e.target.value })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Current CGPA</label>
                    <input
                      value={profile.cgpa}
                      onChange={e => setProfile({ ...profile, cgpa: e.target.value })}
                    />
                  </div>
                </div>
              </div>

              <div className="panel">
                <h3>Verified Skills & Tech Stack</h3>
                <p className="subtext">Add skills to improve your internship match score.</p>
                <form className="inline-form" onSubmit={handleAddSkill}>
                  <input
                    placeholder="Add a skill (e.g. TypeScript, SQL)"
                    value={profile.newSkill}
                    onChange={e => setProfile({ ...profile, newSkill: e.target.value })}
                  />
                  <button type="submit" className="primary-btn">Add</button>
                </form>
                <div className="skill-tags large">
                  {profile.skills.map(skill => (
                    <span key={skill} className="tag removable" onClick={() => handleRemoveSkill(skill)}>
                      {skill} ×
                    </span>
                  ))}
                </div>
              </div>
            </div>
          )}

          {/* ================= STUDENT: SKILL GAP ANALYSIS ================= */}
          {active === "Skill Gap Analysis" && (
            <div className="panel">
              <h3>Industry Readiness & Skill Gap Report</h3>
              <p className="subtext">Comparison between your current profile and top industry requirements.</p>
              <div className="gap-grid">
                {[
                  { role: "Frontend Developer", readiness: 92, have: ["React", "JavaScript", "CSS"], missing: ["TypeScript", "Next.js"] },
                  { role: "Full-Stack Engineer", readiness: 74, have: ["React", "Python", "Git"], missing: ["Node.js", "Docker", "PostgreSQL"] },
                  { role: "Data Analyst", readiness: 65, have: ["Python"], missing: ["SQL", "Power BI", "Statistics"] }
                ].map(item => (
                  <div className="gap-card" key={item.role}>
                    <div className="gap-header">
                      <h4>{item.role}</h4>
                      <span className="match">{item.readiness}% Ready</span>
                    </div>
                    <div className="progress-bar">
                      <div className="progress-fill" style={{ width: `${item.readiness}%` }}></div>
                    </div>
                    <p className="gap-label">Matched Skills:</p>
                    <div className="skill-tags">
                      {item.have.map(s => <span key={s} className="tag good">{s}</span>)}
                    </div>
                    <p className="gap-label">Recommended to Learn:</p>
                    <div className="skill-tags">
                      {item.missing.map(s => <span key={s} className="tag warn">+ {s}</span>)}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* ================= STUDENT: INTERNSHIPS ================= */}
          {active === "Internships" && (
            <>
              <div className="filter-bar">
                <div className="search-input">
                  <Search size={18} />
                  <input
                    placeholder="Search by role, company, or skill..."
                    value={searchQuery}
                    onChange={e => setSearchQuery(e.target.value)}
                  />
                </div>
                <select value={locationFilter} onChange={e => setLocationFilter(e.target.value)}>
                  <option value="All">All Locations</option>
                  <option value="Remote">Remote</option>
                  <option value="Pune">Pune</option>
                  <option value="Mumbai">Mumbai</option>
                  <option value="Bangalore">Bangalore</option>
                </select>
              </div>

              <div className="job-list">
                {filteredJobs.map(job => {
                  const isApplied = applied.some(a => a.id === job.id);
                  return (
                    <div className="job-card" key={job.id}>
                      <div className="job-icon"><Building2 size={22} /></div>
                      <div className="job-info">
                        <div className="job-title-row">
                          <h3>{job.title}</h3>
                          <span className="match">{job.match}% match</span>
                        </div>
                        <p>{job.company} · {job.location} · {job.stipend} · Posted {job.posted}</p>
                        <div className="skill-tags">
                          {job.skills.map(s => <span key={s} className="tag">{s}</span>)}
                        </div>
                      </div>
                      <button
                        className={`primary-btn ${isApplied ? "applied" : ""}`}
                        disabled={isApplied}
                        onClick={() => handleApply(job)}
                      >
                        {isApplied ? "✓ Applied" : "Apply Now"}
                      </button>
                    </div>
                  );
                })}
              </div>
            </>
          )}

          {/* ================= STUDENT: APPLICATIONS ================= */}
          {active === "Applications" && (
            <div className="panel">
              <h3>My Application Tracker ({applied.length})</h3>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Role</th>
                      <th>Company</th>
                      <th>Applied On</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {applied.map(app => (
                      <tr key={app.id}>
                        <td><strong>{app.title}</strong></td>
                        <td>{app.company}</td>
                        <td>{app.date}</td>
                        <td><span className="badge shortlisted">{app.status}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* ================= RECRUITER: POST OPPORTUNITY ================= */}
          {active === "Post Opportunity" && (
            <div className="panel max-w-600">
              <h3>Publish New Internship / Job Role</h3>
              <form onSubmit={handleCreateJob}>
                <div className="form-group">
                  <label>Role Title</label>
                  <input
                    required
                    placeholder="e.g. React Frontend Intern"
                    value={newJob.title}
                    onChange={e => setNewJob({ ...newJob, title: e.target.value })}
                  />
                </div>
                <div className="form-row">
                  <div className="form-group">
                    <label>Location</label>
                    <input
                      value={newJob.location}
                      onChange={e => setNewJob({ ...newJob, location: e.target.value })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Stipend / CTC</label>
                    <input
                      value={newJob.stipend}
                      onChange={e => setNewJob({ ...newJob, stipend: e.target.value })}
                    />
                  </div>
                </div>
                <div className="form-group">
                  <label>Required Skills (comma-separated)</label>
                  <input
                    placeholder="React, JavaScript, Tailwind"
                    value={newJob.skills}
                    onChange={e => setNewJob({ ...newJob, skills: e.target.value })}
                  />
                </div>
                <button type="submit" className="primary-btn">Publish Opportunity</button>
              </form>
            </div>
          )}

          {/* ================= TPO & RECRUITER REMAINING TABS ================= */}
          {["Manage Students", "Companies", "Placement Drives", "Analytics", "Candidates", "Shortlisted", "Offers"].includes(active) && (
            <div className="panel">
              <h3>{active} Directory</h3>
              <p className="subtext">Live status overview for {role} operations.</p>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Student Name</th>
                      <th>Branch</th>
                      <th>CGPA</th>
                      <th>Skills</th>
                      <th>Current Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {candidates.map(c => (
                      <tr key={c.id}>
                        <td><strong>{c.name}</strong></td>
                        <td>{c.branch}</td>
                        <td>{c.cgpa}</td>
                        <td>
                          <div className="skill-tags">
                            {c.skills.map(s => <span key={s} className="tag">{s}</span>)}
                          </div>
                        </td>
                        <td><span className={`badge ${c.status.toLowerCase()}`}>{c.status}</span></td>
                        <td>
                          <div className="btn-group">
                            <button className="small-btn" onClick={() => toggleCandidateStatus(c.id, "Shortlisted")}>
                              Shortlist
                            </button>
                            <button className="small-btn success" onClick={() => toggleCandidateStatus(c.id, "Placed")}>
                              Offer
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

export default function App() {
  const [loggedIn, setLoggedIn] = useState(false);
  const [role, setRole] = useState("Student");
  const [userEmail, setUserEmail] = useState("");

  function handleLogin(selectedRole, email) {
    setRole(selectedRole);
    setUserEmail(email);
    setLoggedIn(true);
  }

  return loggedIn ? (
    <Dashboard
      initialRole={role}
      userEmail={userEmail}
      onLogout={() => setLoggedIn(false)}
    />
  ) : (
    <Login onLogin={handleLogin} />
  );
}