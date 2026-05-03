package com.jobportal.chatbot;

import com.jobportal.repository.JobRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final JobRepository jobRepository;

    public ChatService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public String getReply(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "I'm here to help! Try asking about jobs, skills, resume, or interview tips.";
        }

        String msg = userMessage.toLowerCase().trim();

        // Greeting
        if (msg.matches(".*(hi|hello|hey|howdy|greetings).*")) {
            return "👋 Hello! I'm Placify AI Assistant. I can help you with job listings, resume tips, interview advice, and career guidance. What would you like to know?";
        }

        // Jobs - fetch real data from DB
        if (msg.matches(".*(job|jobs|opening|openings|vacancy|vacancies|position|positions|hiring|work).*")) {
            try {
                List<String> jobs = jobRepository.findAll().stream()
                        .limit(3)
                        .map(j -> "• " + j.getTitle() + " – " + (j.getLocation() != null ? j.getLocation() : "N/A"))
                        .collect(Collectors.toList());
                if (!jobs.isEmpty()) {
                    return "🔍 Here are some open positions:\n" + String.join("\n", jobs)
                            + "\n\nVisit the 'Browse Jobs' page to see all listings and apply!";
                }
            } catch (Exception e) {
                System.err.println("ChatService: Could not fetch jobs – " + e.getMessage());
            }
            return "🔍 We have multiple job openings across IT, Marketing, Healthcare, and more. Click 'Browse Jobs' in the sidebar to explore and apply!";
        }

        // Java specific
        if (msg.matches(".*(java|spring|spring boot|backend).*")) {
            return "☕ For Java roles, make sure you know:\n• Core Java & OOP concepts\n• Spring Boot & REST APIs\n• Hibernate/JPA for databases\n• Maven/Gradle build tools\n\nCheck our Java Developer listings in Browse Jobs!";
        }

        // Python specific
        if (msg.matches(".*(python|django|flask|ml|machine learning|ai|data science).*")) {
            return "🐍 For Python roles, focus on:\n• Python fundamentals & OOP\n• Django or Flask frameworks\n• Libraries: Pandas, NumPy, Scikit-learn\n• SQL & data manipulation skills\n\nBrowse our tech listings for Python opportunities!";
        }

        // Resume tips
        if (msg.matches(".*(resume|cv|curriculum).*")) {
            return "📄 Resume Tips for Success:\n• Keep it to 1-2 pages max\n• Use action verbs (Built, Designed, Led)\n• Quantify achievements (e.g., Improved speed by 40%)\n• Tailor it to each job description\n• Add a strong summary at the top\n\nUse our Resume Analyzer to get personalized feedback! ✨";
        }

        // Interview tips
        if (msg.matches(".*(interview|prepare|preparation|tips|question|answer).*")) {
            return "🎤 Interview Success Tips:\n• Research the company thoroughly\n• Use the STAR method (Situation, Task, Action, Result)\n• Prepare questions to ask the interviewer\n• Practice common HR questions\n• Dress professionally and be punctual\n\nTry our Interview Practice module for mock Q&A! 🎯";
        }

        // Salary
        if (msg.matches(".*(salary|pay|package|ctc|lpa|compensation|earn).*")) {
            return "💰 Salary Ranges (India Market):\n• Junior Developer: ₹3–6 LPA\n• Mid-level Developer: ₹6–14 LPA\n• Senior Developer: ₹14–25 LPA\n• Data Scientist: ₹5–18 LPA\n• Product Manager: ₹10–30 LPA\n\nSalaries vary by company, location, and skills!";
        }

        // Skills
        if (msg.matches(".*(skill|skills|learn|technology|tech|trending|demand|hot).*")) {
            return "🚀 Most In-Demand Skills Right Now:\n• Java / Python / JavaScript\n• React.js / Spring Boot\n• Cloud (AWS, Azure, GCP)\n• Docker & Kubernetes\n• Machine Learning & AI\n• SQL & NoSQL Databases\n\nFocus on one stack and build projects to showcase your skills!";
        }

        // Company info
        if (msg.matches(".*(company|companies|employer|infosys|tcs|wipro|startup).*")) {
            return "🏢 Explore our Popular Companies section to see top employers hiring on Placify! You can view their job listings and apply directly.";
        }

        // Application / apply
        if (msg.matches(".*(apply|application|applied|status|track).*")) {
            return "📋 To apply for a job:\n1. Browse Jobs in the sidebar\n2. Click 'Apply Now' on any listing\n3. Track your applications under 'My Applications'\n\nMake sure your profile is complete before applying!";
        }

        // Profile / account
        if (msg.matches(".*(profile|account|update|edit|bio|photo).*")) {
            return "👤 Keep your profile updated! Go to your Dashboard to add your skills, bio, location, and contact info. A complete profile increases your chances of being noticed by employers!";
        }

        // Help / what can you do
        if (msg.matches(".*(help|what can you|what do you|capabilities|feature|assist).*")) {
            return "🤖 I'm Placify AI Assistant! Here's what I can help with:\n• 🔍 Browse job openings\n• 📄 Resume writing tips\n• 🎤 Interview preparation\n• 💰 Salary information\n• 🚀 In-demand skills\n• 🏢 Company information\n\nJust type your question!";
        }

        // Default fallback
        return "🤔 I'm not sure about that, but I'm here to help! Try asking about:\n• Jobs or openings\n• Resume tips\n• Interview preparation\n• Salary ranges\n• In-demand skills";
    }
}
