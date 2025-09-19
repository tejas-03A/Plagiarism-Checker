// Advanced Plagiarism Checker JavaScript
document.addEventListener('DOMContentLoaded', function() {
    initializeTabs();
    initializeFileUpload();
    initializeFormValidation();
    initializeAnimations();
    initializeCharts();
});

// Tab functionality
function initializeTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    const tabContents = document.querySelectorAll('.tab-content');

    tabBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            // Remove active class from all buttons and contents
            tabBtns.forEach(b => b.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));

            // Add active class to clicked button and corresponding content
            btn.classList.add('active');
            const tabId = btn.getAttribute('data-tab') + '-tab';
            document.getElementById(tabId).classList.add('active');

            // Reset file inputs when switching tabs
            resetFileInputs();
        });
    });
}

// File upload functionality
function initializeFileUpload() {
    const fileInputs = document.querySelectorAll('input[type="file"]');
    
    fileInputs.forEach(input => {
        const fileInfo = input.id === 'singleFile' 
            ? document.getElementById('singleFileInfo')
            : document.getElementById('compareFilesInfo');

        input.addEventListener('change', (e) => {
            const files = e.target.files;
            updateFileInfo(files, fileInfo, input.multiple);
        });

        // Drag and drop functionality
        const dropArea = input.closest('.file-input').querySelector('.file-drop-area');
        
        ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
            dropArea.addEventListener(eventName, preventDefaults, false);
        });

        ['dragenter', 'dragover'].forEach(eventName => {
            dropArea.addEventListener(eventName, () => highlight(dropArea), false);
        });

        ['dragleave', 'drop'].forEach(eventName => {
            dropArea.addEventListener(eventName, () => unhighlight(dropArea), false);
        });

        dropArea.addEventListener('drop', (e) => handleDrop(e, input, fileInfo), false);
    });
}

function preventDefaults(e) {
    e.preventDefault();
    e.stopPropagation();
}

function highlight(element) {
    element.style.borderColor = '#667eea';
    element.style.backgroundColor = '#f8f9ff';
    element.style.transform = 'scale(1.02)';
}

function unhighlight(element) {
    element.style.borderColor = '';
    element.style.backgroundColor = '';
    element.style.transform = '';
}

function handleDrop(e, input, fileInfo) {
    const dt = e.dataTransfer;
    const files = dt.files;
    input.files = files;
    
    // Trigger change event
    const event = new Event('change');
    input.dispatchEvent(event);
}

function updateFileInfo(files, fileInfoElement, isMultiple) {
    if (files.length === 0) {
        fileInfoElement.innerHTML = '';
        return;
    }

    if (isMultiple) {
        fileInfoElement.innerHTML = `
            <div class="file-list">
                <h4>Selected Files (${files.length})</h4>
                ${Array.from(files).map(file => `
                    <div class="file-item">
                        <i class="fas fa-file"></i>
                        <span>${file.name}</span>
                        <small>(${formatFileSize(file.size)})</small>
                    </div>
                `).join('')}
            </div>
        `;
    } else {
        const file = files[0];
        fileInfoElement.innerHTML = `
            <div class="file-item">
                <i class="fas fa-file"></i>
                <div>
                    <strong>${file.name}</strong>
                    <br>
                    <small>${formatFileSize(file.size)} • ${file.type}</small>
                </div>
            </div>
        `;
    }
}

function formatFileSize(bytes) {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

function resetFileInputs() {
    document.getElementById('singleFile').value = '';
    document.getElementById('compareFiles').value = '';
    document.getElementById('singleFileInfo').innerHTML = '';
    document.getElementById('compareFilesInfo').innerHTML = '';
}

// Form validation
function initializeFormValidation() {
    const forms = document.querySelectorAll('form');
    
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            const fileInput = this.querySelector('input[type="file"]');
            const files = fileInput.files;
            
            // Basic validation
            if (files.length === 0) {
                e.preventDefault();
                showError('Please select at least one file.');
                return;
            }

            if (fileInput.multiple && files.length < 2) {
                e.preventDefault();
                showError('Please select at least two files for comparison.');
                return;
            }

            // File type validation
            const invalidFiles = Array.from(files).filter(file => {
                const extension = file.name.split('.').pop().toLowerCase();
                return !['txt', 'pdf', 'doc', 'docx'].includes(extension);
            });

            if (invalidFiles.length > 0) {
                e.preventDefault();
                showError('Invalid file type. Please upload only TXT, PDF, DOC, or DOCX files.');
                return;
            }

            // File size validation (10MB max)
            const oversizedFiles = Array.from(files).filter(file => file.size > 10 * 1024 * 1024);
            if (oversizedFiles.length > 0) {
                e.preventDefault();
                showError('File size too large. Maximum file size is 10MB.');
                return;
            }

            // Show loading state
            showLoading(this);
        });
    });
}

// Animations
function initializeAnimations() {
    // Animate progress bars
    const progressBars = document.querySelectorAll('.meter-fill');
    progressBars.forEach(bar => {
        const width = bar.style.width;
        bar.style.width = '0%';
        
        setTimeout(() => {
            bar.style.transition = 'width 1.5s ease-in-out';
            bar.style.width = width;
        }, 300);
    });

    // Animate cards on scroll
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, observerOptions);

    document.querySelectorAll('.analysis-card, .risk-card, .comparison-card').forEach(card => {
        card.style.opacity = '0';
        card.style.transform = 'translateY(20px)';
        card.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
        observer.observe(card);
    });
}

// Charts
function initializeCharts() {
    const riskMeters = document.querySelectorAll('.risk-meter');
    riskMeters.forEach(meter => {
        const fill = meter.querySelector('.meter-fill');
        const width = fill.style.width;
        
        // Animate the fill
        setTimeout(() => {
            fill.style.width = width;
        }, 500);
    });
}

// Utility functions
function showError(message) {
    // Remove existing errors
    const existingErrors = document.querySelectorAll('.alert-error');
    existingErrors.forEach(error => error.remove());

    // Create new error
    const errorDiv = document.createElement('div');
    errorDiv.className = 'alert alert-error';
    errorDiv.innerHTML = `
        <i class="fas fa-exclamation-circle"></i>
        <span>${message}</span>
    `;

    // Insert error
    const container = document.querySelector('.container');
    const firstChild = container.firstElementChild;
    container.insertBefore(errorDiv, firstChild);

    // Auto remove
    setTimeout(() => {
        errorDiv.style.opacity = '0';
        errorDiv.style.transition = 'opacity 0.5s ease';
        setTimeout(() => errorDiv.remove(), 500);
    }, 5000);
}

function showLoading(form) {
    const button = form.querySelector('button[type="submit"]');
    const originalText = button.innerHTML;
    
    button.innerHTML = `
        <div class="loading"></div>
        Processing...
    `;
    button.disabled = true;

    // Store original content for potential reset
    button.setAttribute('data-original', originalText);
}

function resetLoading() {
    const buttons = document.querySelectorAll('button[type="submit"]');
    buttons.forEach(button => {
        if (button.hasAttribute('data-original')) {
            button.innerHTML = button.getAttribute('data-original');
            button.disabled = false;
        }
    });
}

// Export for potential module usage
if (typeof module !== 'undefined' && module.exports) {
    module.exports = {
        initializeTabs,
        initializeFileUpload,
        initializeFormValidation,
        showError,
        showLoading,
        resetLoading
    };
}

// Service worker for offline functionality (optional)
if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('/sw.js')
        .then(() => console.log('Service Worker registered'))
        .catch(err => console.log('Service Worker registration failed:', err));
}