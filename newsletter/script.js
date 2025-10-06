// Newsletter JavaScript
document.addEventListener('DOMContentLoaded', function() {
    // Set current date
    const currentDate = new Date();
    const dateOptions = { 
        weekday: 'long', 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric' 
    };
    document.getElementById('current-date').textContent = 
        currentDate.toLocaleDateString('en-US', dateOptions);

    // Add smooth scrolling for internal links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });

    // Add hover effects to article cards
    const articleCards = document.querySelectorAll('.article-card');
    articleCards.forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-8px)';
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.transform = 'translateY(0)';
        });
    });

    // Add click handlers for article cards
    articleCards.forEach(card => {
        card.addEventListener('click', function() {
            // Add a subtle animation when clicked
            this.style.transform = 'scale(0.98)';
            setTimeout(() => {
                this.style.transform = 'translateY(-8px)';
            }, 150);
        });
    });

    // Add animation to stats on scroll
    const observerOptions = {
        threshold: 0.5,
        rootMargin: '0px 0px -50px 0px'
    };

    const statsObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                animateStats();
                statsObserver.unobserve(entry.target);
            }
        });
    }, observerOptions);

    const statsSection = document.querySelector('.stats-section');
    if (statsSection) {
        statsObserver.observe(statsSection);
    }

    // Animate stats numbers
    function animateStats() {
        const statNumbers = document.querySelectorAll('.stat-content h3');
        statNumbers.forEach(stat => {
            const finalValue = stat.textContent;
            const isPercentage = finalValue.includes('%');
            const isK = finalValue.includes('K');
            const isMin = finalValue.includes('min');
            const isDecimal = finalValue.includes('.');
            
            let numericValue;
            if (isK) {
                numericValue = parseFloat(finalValue.replace('K+', ''));
            } else if (isMin) {
                numericValue = parseFloat(finalValue.replace('min', ''));
            } else if (isDecimal) {
                numericValue = parseFloat(finalValue);
            } else {
                numericValue = parseInt(finalValue);
            }

            let currentValue = 0;
            const increment = numericValue / 50;
            const timer = setInterval(() => {
                currentValue += increment;
                if (currentValue >= numericValue) {
                    currentValue = numericValue;
                    clearInterval(timer);
                }
                
                let displayValue = Math.floor(currentValue);
                if (isDecimal) {
                    displayValue = currentValue.toFixed(1);
                }
                if (isK) {
                    displayValue += 'K+';
                } else if (isMin) {
                    displayValue += 'min';
                } else if (isPercentage) {
                    displayValue += '%';
                }
                
                stat.textContent = displayValue;
            }, 30);
        });
    }

    // Add loading animation
    const newsletterContainer = document.querySelector('.newsletter-container');
    newsletterContainer.style.opacity = '0';
    newsletterContainer.style.transform = 'translateY(30px)';
    
    setTimeout(() => {
        newsletterContainer.style.transition = 'all 0.6s ease-out';
        newsletterContainer.style.opacity = '1';
        newsletterContainer.style.transform = 'translateY(0)';
    }, 100);

    // Add parallax effect to header
    window.addEventListener('scroll', () => {
        const scrolled = window.pageYOffset;
        const header = document.querySelector('.newsletter-header');
        if (header) {
            header.style.transform = `translateY(${scrolled * 0.5}px)`;
        }
    });

    // Add typing effect to featured title
    const featuredTitle = document.getElementById('featured-title');
    if (featuredTitle) {
        const originalText = featuredTitle.textContent;
        featuredTitle.textContent = '';
        
        let i = 0;
        const typeWriter = () => {
            if (i < originalText.length) {
                featuredTitle.textContent += originalText.charAt(i);
                i++;
                setTimeout(typeWriter, 50);
            }
        };
        
        setTimeout(typeWriter, 1000);
    }

    // Add random color variations to article cards
    const colors = [
        'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
        'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
        'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
        'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
        'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
    ];

    articleCards.forEach((card, index) => {
        const image = card.querySelector('.placeholder-image');
        if (image) {
            image.style.background = colors[index % colors.length];
        }
    });

    // Add newsletter subscription form (if needed)
    function addSubscriptionForm() {
        const subscriptionHTML = `
            <div class="subscription-section">
                <div class="subscription-content">
                    <h3>Stay Updated</h3>
                    <p>Get the latest tech and AI news delivered to your inbox every week.</p>
                    <form class="subscription-form">
                        <input type="email" placeholder="Enter your email address" required>
                        <button type="submit">Subscribe</button>
                    </form>
                </div>
            </div>
        `;
        
        const footer = document.querySelector('.newsletter-footer');
        if (footer) {
            footer.insertAdjacentHTML('beforebegin', subscriptionHTML);
        }
    }

    // Add keyboard navigation
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            // Reset any hover states
            articleCards.forEach(card => {
                card.style.transform = 'translateY(0)';
            });
        }
    });

    // Add print styles
    const printStyles = `
        @media print {
            body { background: white !important; }
            .newsletter-container { box-shadow: none !important; }
            .newsletter-header { background: #667eea !important; }
            .featured-story { background: #f093fb !important; }
            .stats-section { background: #667eea !important; }
        }
    `;
    
    const styleSheet = document.createElement('style');
    styleSheet.textContent = printStyles;
    document.head.appendChild(styleSheet);
});

// Utility functions
function formatDate(date) {
    return new Intl.DateTimeFormat('en-US', {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    }).format(date);
}

function generateRandomId() {
    return Math.random().toString(36).substr(2, 9);
}

// Export functions for potential use in other scripts
window.NewsletterUtils = {
    formatDate,
    generateRandomId
};