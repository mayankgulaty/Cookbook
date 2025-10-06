// Newsletter Content Management System
class NewsletterContentManager {
    constructor() {
        this.content = {
            featured: {
                title: "Revolutionary AI Breakthrough Changes Everything",
                excerpt: "A groundbreaking development in artificial intelligence promises to transform how we interact with technology, with implications spanning from healthcare to creative industries.",
                link: "#"
            },
            tech: [
                {
                    title: "New Programming Language Gains Traction",
                    excerpt: "Developers are flocking to this new language that promises better performance and easier syntax.",
                    category: "Programming",
                    time: "2 hours ago",
                    link: "#"
                },
                {
                    title: "Cloud Computing Trends for 2024",
                    excerpt: "Major cloud providers announce new services and pricing models that could reshape the industry.",
                    category: "Cloud",
                    time: "4 hours ago",
                    link: "#"
                },
                {
                    title: "Mobile App Development Revolution",
                    excerpt: "New frameworks are making cross-platform development faster and more efficient than ever.",
                    category: "Mobile",
                    time: "6 hours ago",
                    link: "#"
                }
            ],
            ai: [
                {
                    title: "GPT-5 Rumors and Speculation",
                    excerpt: "Industry insiders suggest the next generation of language models could arrive sooner than expected.",
                    category: "AI",
                    time: "1 hour ago",
                    link: "#"
                },
                {
                    title: "Machine Learning in Healthcare",
                    excerpt: "New AI models are helping doctors diagnose diseases with unprecedented accuracy.",
                    category: "Healthcare AI",
                    time: "3 hours ago",
                    link: "#"
                },
                {
                    title: "Autonomous Vehicles Hit New Milestone",
                    excerpt: "Self-driving cars achieve new safety records, bringing us closer to widespread adoption.",
                    category: "Autonomous Tech",
                    time: "5 hours ago",
                    link: "#"
                }
            ],
            general: [
                {
                    title: "Tech Industry Job Market Update",
                    excerpt: "Despite economic uncertainties, tech jobs continue to show strong growth in specific sectors.",
                    category: "Career",
                    time: "2 hours ago",
                    link: "#"
                },
                {
                    title: "Cybersecurity Threats on the Rise",
                    excerpt: "New report highlights emerging security challenges and how to protect your digital assets.",
                    category: "Security",
                    time: "4 hours ago",
                    link: "#"
                },
                {
                    title: "Green Technology Innovations",
                    excerpt: "Tech companies are leading the charge in sustainable technology solutions for a greener future.",
                    category: "Sustainability",
                    time: "6 hours ago",
                    link: "#"
                }
            ]
        };
    }

    // Update featured story
    updateFeatured(title, excerpt, link = "#") {
        this.content.featured = { title, excerpt, link };
        this.updateDOM();
    }

    // Add new tech article
    addTechArticle(title, excerpt, category, time, link = "#") {
        this.content.tech.unshift({ title, excerpt, category, time, link });
        // Keep only the latest 3 articles
        if (this.content.tech.length > 3) {
            this.content.tech = this.content.tech.slice(0, 3);
        }
        this.updateDOM();
    }

    // Add new AI article
    addAIArticle(title, excerpt, category, time, link = "#") {
        this.content.ai.unshift({ title, excerpt, category, time, link });
        if (this.content.ai.length > 3) {
            this.content.ai = this.content.ai.slice(0, 3);
        }
        this.updateDOM();
    }

    // Add new general news article
    addGeneralArticle(title, excerpt, category, time, link = "#") {
        this.content.general.unshift({ title, excerpt, category, time, link });
        if (this.content.general.length > 3) {
            this.content.general = this.content.general.slice(0, 3);
        }
        this.updateDOM();
    }

    // Update DOM with current content
    updateDOM() {
        // Update featured story
        const featuredTitle = document.getElementById('featured-title');
        const featuredExcerpt = document.getElementById('featured-excerpt');
        if (featuredTitle) featuredTitle.textContent = this.content.featured.title;
        if (featuredExcerpt) featuredExcerpt.textContent = this.content.featured.excerpt;

        // Update tech articles
        this.updateArticleSection('tech', this.content.tech);
        
        // Update AI articles
        this.updateArticleSection('ai', this.content.ai);
        
        // Update general articles
        this.updateArticleSection('general', this.content.general);
    }

    // Update a specific article section
    updateArticleSection(section, articles) {
        articles.forEach((article, index) => {
            const titleId = `${section}-${index + 1}-title`;
            const excerptId = `${section}-${index + 1}-excerpt`;
            
            const titleEl = document.getElementById(titleId);
            const excerptEl = document.getElementById(excerptId);
            
            if (titleEl) titleEl.textContent = article.title;
            if (excerptEl) excerptEl.textContent = article.excerpt;
        });
    }

    // Load content from JSON file
    async loadFromFile(filePath) {
        try {
            const response = await fetch(filePath);
            const data = await response.json();
            this.content = { ...this.content, ...data };
            this.updateDOM();
        } catch (error) {
            console.error('Error loading content:', error);
        }
    }

    // Save content to JSON file
    saveToFile() {
        const dataStr = JSON.stringify(this.content, null, 2);
        const dataBlob = new Blob([dataStr], { type: 'application/json' });
        const url = URL.createObjectURL(dataBlob);
        
        const link = document.createElement('a');
        link.href = url;
        link.download = 'newsletter-content.json';
        link.click();
        
        URL.revokeObjectURL(url);
    }

    // Get current content as JSON
    getContent() {
        return JSON.stringify(this.content, null, 2);
    }

    // Load sample current tech/AI news
    loadSampleContent() {
        const sampleContent = {
            featured: {
                title: "OpenAI's GPT-4o Mini Revolutionizes AI Accessibility",
                excerpt: "The new lightweight model brings advanced AI capabilities to mobile devices and edge computing, making AI more accessible than ever before.",
                link: "#"
            },
            tech: [
                {
                    title: "Rust 1.80 Released with Performance Improvements",
                    excerpt: "The latest Rust release brings significant performance gains and new language features that make systems programming even more efficient.",
                    category: "Programming",
                    time: "2 hours ago",
                    link: "#"
                },
                {
                    title: "AWS Announces New AI-Powered Cloud Services",
                    excerpt: "Amazon Web Services introduces Bedrock Studio and new AI inference capabilities that could reshape cloud computing costs.",
                    category: "Cloud",
                    time: "4 hours ago",
                    link: "#"
                },
                {
                    title: "React 19 Beta Brings Major Performance Updates",
                    excerpt: "The latest React beta introduces concurrent features and improved server-side rendering that could change how we build web apps.",
                    category: "Web Development",
                    time: "6 hours ago",
                    link: "#"
                }
            ],
            ai: [
                {
                    title: "Google's Gemini 2.0 Shows Human-Level Reasoning",
                    excerpt: "New research demonstrates that the latest Gemini model can solve complex reasoning tasks at levels comparable to human experts.",
                    category: "AI Research",
                    time: "1 hour ago",
                    link: "#"
                },
                {
                    title: "AI-Powered Drug Discovery Accelerates by 10x",
                    excerpt: "New machine learning models are dramatically reducing the time and cost of discovering new pharmaceutical compounds.",
                    category: "Healthcare AI",
                    time: "3 hours ago",
                    link: "#"
                },
                {
                    title: "Tesla's FSD Beta Reaches 99.9% Safety Milestone",
                    excerpt: "Tesla's Full Self-Driving system achieves unprecedented safety records, bringing fully autonomous vehicles closer to reality.",
                    category: "Autonomous Tech",
                    time: "5 hours ago",
                    link: "#"
                }
            ],
            general: [
                {
                    title: "Tech Layoffs Slow as AI Jobs Surge 300%",
                    excerpt: "While traditional tech roles face challenges, AI-related positions are experiencing explosive growth across all industries.",
                    category: "Career",
                    time: "2 hours ago",
                    link: "#"
                },
                {
                    title: "New Cybersecurity Framework for AI Systems",
                    excerpt: "NIST releases comprehensive guidelines for securing AI systems against emerging threats and adversarial attacks.",
                    category: "Security",
                    time: "4 hours ago",
                    link: "#"
                },
                {
                    title: "Microsoft's Carbon-Negative Data Centers Go Live",
                    excerpt: "The tech giant's new sustainable infrastructure initiative removes more carbon from the atmosphere than it produces.",
                    category: "Sustainability",
                    time: "6 hours ago",
                    link: "#"
                }
            ]
        };

        this.content = sampleContent;
        this.updateDOM();
    }
}

// Initialize content manager
const contentManager = new NewsletterContentManager();

// Load sample content when page loads
document.addEventListener('DOMContentLoaded', () => {
    contentManager.loadSampleContent();
});

// Export for global access
window.NewsletterContentManager = NewsletterContentManager;
window.contentManager = contentManager;