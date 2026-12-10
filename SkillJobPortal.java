import java.awt.*;
import java.util.*;
import javax.swing.*;

/* ---------- Candidate skill profile ---------- */
class SkillProfile {
    String candidateId, name;
    Set<String> skills = new LinkedHashSet<>();

    SkillProfile(String id, String n) {
        candidateId = id;
        name = n;
    }

    void addSkill(String s) {
        if (!s.trim().isEmpty()) skills.add(s.trim().toLowerCase());
    }

    // match % = matched required skills / total required skills x 100
    double matchScore(Set<String> required) {
        if (required.isEmpty()) return 0;
        int hit = 0;
        for (String r : required)
            if (skills.contains(r)) hit++;
        return 100.0 * hit / required.size();
    }

    Set<String> missingSkills(Set<String> required) {
        Set<String> m = new LinkedHashSet<>(required);
        m.removeAll(skills);
        return m;
    }
}

/* ---------- Job posting ---------- */
class JobPosting {
    String jobId, title;
    Set<String> required = new LinkedHashSet<>();

    JobPosting(String id, String t) {
        jobId = id;
        title = t;
    }

    void addRequired(String s) {
        if (!s.trim().isEmpty()) required.add(s.trim().toLowerCase());
    }
}

/* ---------- Portal logic (validation + operations) ---------- */
class Portal {
    Map<String, SkillProfile> profiles = new LinkedHashMap<>();
    Map<String, JobPosting> jobs = new LinkedHashMap<>();
    Map<String, String> courses = new HashMap<>();

    Portal() {
        courses.put("java", "Core Java Programming");
        courses.put("python", "Python for Beginners");
        courses.put("sql", "SQL and Databases");
        courses.put("html", "HTML5 Basics");
        courses.put("css", "CSS Styling");
        courses.put("javascript", "JavaScript Essentials");
        courses.put("react", "React Fundamentals");
        courses.put("machine learning", "Machine Learning Basics");
        courses.put("statistics", "Statistics for Data Science");
        courses.put("excel", "Excel for Analysis");
    }

    String addProfile(String id, String name, String skillText) {
        if (id.isEmpty() || name.isEmpty()) return "Error: ID and name are required";
        if (profiles.containsKey(id)) return "Error: Candidate ID already exists";
        SkillProfile p = new SkillProfile(id, name);
        for (String s : skillText.split(",")) p.addSkill(s);
        if (p.skills.isEmpty()) return "Error: Enter at least one skill";
        profiles.put(id, p);
        return "Profile saved: " + name + " " + p.skills;
    }

    String postJob(String id, String title, String skillText) {
        if (id.isEmpty() || title.isEmpty()) return "Error: Job ID and title are required";
        if (jobs.containsKey(id)) return "Error: Job ID already exists";
        JobPosting j = new JobPosting(id, title);
        for (String s : skillText.split(",")) j.addRequired(s);
        if (j.required.isEmpty()) return "Error: Enter required skills";
        jobs.put(id, j);
        return "Job posted: " + title + " " + j.required;
    }

    String match(String candId, String jobId) {
        SkillProfile p = profiles.get(candId);
        JobPosting j = jobs.get(jobId);
        if (p == null) return "Error: Candidate ID not found";
        if (j == null) return "Error: Job ID not found";

        double score = p.matchScore(j.required);
        Set<String> missing = p.missingSkills(j.required);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s -> %s%nMatch score: %.0f%%%n", p.name, j.title, score));
        sb.append(score >= 70 ? "Status: Shortlist\n" : "Status: Upskill\n");
        if (!missing.isEmpty()) {
            sb.append("Missing skills: ").append(missing).append("\nLearning recommendations:\n");
            for (String m : missing)
                sb.append("  - ").append(courses.getOrDefault(m, "Course on " + m)).append("\n");
        }
        return sb.toString();
    }

    String listAll() {
        StringBuilder sb = new StringBuilder("Profiles:\n");
        for (SkillProfile p : profiles.values())
            sb.append("  ").append(p.candidateId).append(" ").append(p.name).append(" ").append(p.skills).append("\n");
        sb.append("Jobs:\n");
        for (JobPosting j : jobs.values())
            sb.append("  ").append(j.jobId).append(" ").append(j.title).append(" ").append(j.required).append("\n");
        return sb.toString();
    }
}

/* ---------- Front end (Swing form) ---------- */
public class SkillJobPortal extends JFrame {
    Portal portal = new Portal();
    JTextField candId = new JTextField(), candName = new JTextField(), candSkills = new JTextField();
    JTextField jobId = new JTextField(), jobTitle = new JTextField(), jobSkills = new JTextField();
    JTextArea output = new JTextArea(12, 40);

    SkillJobPortal() {
        super("Digital Skill and Job Matching Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Candidate ID:"));          form.add(candId);
        form.add(new JLabel("Candidate name:"));        form.add(candName);
        form.add(new JLabel("Skills (comma separated):")); form.add(candSkills);
        form.add(new JLabel("Job ID:"));                form.add(jobId);
        form.add(new JLabel("Job title:"));             form.add(jobTitle);
        form.add(new JLabel("Required skills:"));       form.add(jobSkills);

        JButton add = new JButton("Add Profile");
        JButton post = new JButton("Post Job");
        JButton match = new JButton("Match");
        JButton list = new JButton("Show All");
        JPanel buttons = new JPanel();
        buttons.add(add); buttons.add(post); buttons.add(match); buttons.add(list);

        add.addActionListener(e -> output.setText(
            portal.addProfile(candId.getText().trim(), candName.getText().trim(), candSkills.getText())));
        post.addActionListener(e -> output.setText(
            portal.postJob(jobId.getText().trim(), jobTitle.getText().trim(), jobSkills.getText())));
        match.addActionListener(e -> output.setText(
            portal.match(candId.getText().trim(), jobId.getText().trim())));
        list.addActionListener(e -> output.setText(portal.listAll()));

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(form, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        add(new JScrollPane(output), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);

        // sample data so the portal can be tried immediately
        portal.addProfile("C101", "Asha", "sql, python, excel");
        portal.addProfile("C102", "Anil", "html, css");
        portal.postJob("J01", "Data Analyst", "sql, python, excel, statistics");
        portal.postJob("J02", "Web Developer", "html, css, javascript, react");
        output.setText("Sample data loaded. Try: Candidate C102, Job J02, then click Match.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SkillJobPortal().setVisible(true));
    }
}
