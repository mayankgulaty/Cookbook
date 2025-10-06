// Admin Panel JavaScript
let articleCounters = {
    tech: 0,
    ai: 0,
    general: 0
};

document.addEventListener('DOMContentLoaded', function() {
    // Load current content into forms
    loadCurrentContent();
    
    // Set up event listeners
    setupEventListeners();
});

function loadCurrentContent() {
    // Load featured story
    if (contentManager && contentManager.content) {
        const featured = contentManager.content.featured;
        document.getElementById('featured-title').value = featured.title || '';
        document.getElementById('featured-excerpt').value = featured.excerpt || '';
        document.getElementById('featured-link').value = featured.link || '';
        
        // Load articles
        loadArticles('tech', contentManager.content.tech);
        loadArticles('ai', contentManager.content.ai);
        loadArticles('general', contentManager.content.general);
    }
}

function loadArticles(section, articles) {
    const container = document.getElementById(`${section}-articles`);
    container.innerHTML = '';
    
    articles.forEach((article, index) => {
        addArticleForm(section, article, index);
    });
}

function addArticleForm(section, article = null, index = null) {
    const container = document.getElementById(`${section}-articles`);
    const articleIndex = index !== null ? index : articleCounters[section]++;
    
    const articleForm = document.createElement('div');
    articleForm.className = 'article-form';
    articleForm.innerHTML = `
        <h3>Article ${articleIndex + 1}</h3>
        <button type="button" class="remove-article" onclick="removeArticle('${section}', ${articleIndex})">
            <i class="fas fa-times"></i>
        </button>
        <div class="form-row">
            <div class="form-group">
                <label>Title</label>
                <input type="text" id="${section}-${articleIndex}-title" value="${article ? article.title : ''}" placeholder="Enter article title">
            </div>
            <div class="form-group">
                <label>Category</label>
                <input type="text" id="${section}-${articleIndex}-category" value="${article ? article.category : ''}" placeholder="Enter category">
            </div>
        </div>
        <div class="form-group">
            <label>Excerpt</label>
            <textarea id="${section}-${articleIndex}-excerpt" placeholder="Enter article excerpt">${article ? article.excerpt : ''}</textarea>
        </div>
        <div class="form-row">
            <div class="form-group">
                <label>Time</label>
                <input type="text" id="${section}-${articleIndex}-time" value="${article ? article.time : ''}" placeholder="e.g., 2 hours ago">
            </div>
            <div class="form-group">
                <label>Link</label>
                <input type="url" id="${section}-${articleIndex}-link" value="${article ? article.link : ''}" placeholder="Enter article link">
            </div>
        </div>
        <div class="article-actions">
            <button type="button" class="btn btn-primary" onclick="updateArticle('${section}', ${articleIndex})">
                <i class="fas fa-save"></i> Update
            </button>
        </div>
    `;
    
    container.appendChild(articleForm);
}

function removeArticle(section, index) {
    if (confirm('Are you sure you want to remove this article?')) {
        const container = document.getElementById(`${section}-articles`);
        const articleForm = container.children[index];
        if (articleForm) {
            articleForm.remove();
        }
    }
}

function addTechArticle() {
    addArticleForm('tech');
}

function addAIArticle() {
    addArticleForm('ai');
}

function addGeneralArticle() {
    addArticleForm('general');
}

function updateFeatured() {
    const title = document.getElementById('featured-title').value;
    const excerpt = document.getElementById('featured-excerpt').value;
    const link = document.getElementById('featured-link').value;
    
    if (!title || !excerpt) {
        showMessage('Please fill in all required fields for the featured story.', 'error');
        return;
    }
    
    contentManager.updateFeatured(title, excerpt, link);
    showMessage('Featured story updated successfully!', 'success');
}

function updateArticle(section, index) {
    const title = document.getElementById(`${section}-${index}-title`).value;
    const excerpt = document.getElementById(`${section}-${index}-excerpt`).value;
    const category = document.getElementById(`${section}-${index}-category`).value;
    const time = document.getElementById(`${section}-${index}-time`).value;
    const link = document.getElementById(`${section}-${index}-link`).value;
    
    if (!title || !excerpt || !category) {
        showMessage('Please fill in all required fields for the article.', 'error');
        return;
    }
    
    // Update the content manager
    const article = { title, excerpt, category, time, link };
    
    if (section === 'tech') {
        contentManager.content.tech[index] = article;
    } else if (section === 'ai') {
        contentManager.content.ai[index] = article;
    } else if (section === 'general') {
        contentManager.content.general[index] = article;
    }
    
    contentManager.updateDOM();
    showMessage('Article updated successfully!', 'success');
}

function previewNewsletter() {
    // Open newsletter in new window
    window.open('index.html', '_blank');
}

function loadSampleContent() {
    if (confirm('This will replace all current content with sample content. Are you sure?')) {
        contentManager.loadSampleContent();
        loadCurrentContent();
        showMessage('Sample content loaded successfully!', 'success');
    }
}

function exportContent() {
    const content = contentManager.getContent();
    const blob = new Blob([content], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    
    const link = document.createElement('a');
    link.href = url;
    link.download = 'newsletter-content.json';
    link.click();
    
    URL.revokeObjectURL(url);
    showMessage('Content exported successfully!', 'success');
}

function showMessage(text, type = 'info') {
    // Remove existing messages
    const existingMessages = document.querySelectorAll('.message');
    existingMessages.forEach(msg => msg.remove());
    
    // Create new message
    const message = document.createElement('div');
    message.className = `message ${type}`;
    message.textContent = text;
    
    // Insert at top of main content
    const main = document.querySelector('.admin-main');
    main.insertBefore(message, main.firstChild);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (message.parentNode) {
            message.remove();
        }
    }, 5000);
}

function setupEventListeners() {
    // Auto-save on input change (optional)
    const inputs = document.querySelectorAll('input, textarea');
    inputs.forEach(input => {
        input.addEventListener('blur', function() {
            // Auto-save could be implemented here
        });
    });
}

// Keyboard shortcuts
document.addEventListener('keydown', function(e) {
    // Ctrl+S to save all
    if (e.ctrlKey && e.key === 's') {
        e.preventDefault();
        updateFeatured();
        showMessage('All changes saved!', 'success');
    }
    
    // Ctrl+P to preview
    if (e.ctrlKey && e.key === 'p') {
        e.preventDefault();
        previewNewsletter();
    }
});

// Warn before leaving if there are unsaved changes
let hasUnsavedChanges = false;

document.addEventListener('input', function() {
    hasUnsavedChanges = true;
});

window.addEventListener('beforeunload', function(e) {
    if (hasUnsavedChanges) {
        e.preventDefault();
        e.returnValue = 'You have unsaved changes. Are you sure you want to leave?';
    }
});

// Reset unsaved changes flag when saving
function resetUnsavedChanges() {
    hasUnsavedChanges = false;
}

// Override update functions to reset flag
const originalUpdateFeatured = updateFeatured;
updateFeatured = function() {
    originalUpdateFeatured();
    resetUnsavedChanges();
};

const originalUpdateArticle = updateArticle;
updateArticle = function(section, index) {
    originalUpdateArticle(section, index);
    resetUnsavedChanges();
};