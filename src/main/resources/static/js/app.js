const volumeRange = document.getElementById('volumeRange');
const budgetRange = document.getElementById('budgetRange');
const durationRange = document.getElementById('durationRange');
const volVal = document.getElementById('volVal');
const budgetVal = document.getElementById('budgetVal');
const durationVal = document.getElementById('durationVal');
const campaignSelect = document.getElementById('campaignSelect');
const runScenarioBtn = document.getElementById('runScenarioBtn');
const scenarioResult = document.getElementById('scenarioResult');
const uploadForm = document.getElementById('uploadForm');
const uploadResult = document.getElementById('uploadResult');

function syncSlider(range, badge) {
    if (range && badge) {
        badge.innerText = range.value;
        range.addEventListener('input', () => badge.innerText = range.value);
    }
}
syncSlider(volumeRange, volVal);
syncSlider(budgetRange, budgetVal);
syncSlider(durationRange, durationVal);

if (campaignSelect) {
    campaignSelect.addEventListener('change', () => {
        window.location.href = `/workbench?campaignId=${campaignSelect.value}`;
    });
}

if (runScenarioBtn) {
    runScenarioBtn.addEventListener('click', async () => {
        const campaignId = campaignSelect.value;
        const url = `/api/campaigns/${campaignId}/what-if?volumeChangePct=${volumeRange.value}&budgetChangePct=${budgetRange.value}&durationWeeks=${durationRange.value}`;
        const response = await fetch(url);
        const data = await response.json();
        scenarioResult.innerHTML = `
            <div class="mb-2"><span class="text-secondary">Scenario:</span> <strong>${data.scenarioName}</strong></div>
            <div class="mb-2"><span class="text-secondary">Suggested Units:</span> <strong>${data.suggestedUnits}</strong></div>
            <div class="mb-2"><span class="text-secondary">Suggested Budget:</span> <strong>$${data.suggestedBudgetUsd}</strong></div>
            <div class="mb-2"><span class="text-secondary">Unit Cost:</span> <strong>$${data.suggestedUnitCostUsd}</strong></div>
            <div class="mb-2"><span class="text-secondary">Risk:</span> <span class="badge bg-warning text-dark">${data.riskLevel}</span></div>
            <div class="small text-secondary">${data.narrative}</div>`;
    });
}

if (uploadForm) {
    uploadForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fileInput = document.getElementById('forecastFile');
        if (!fileInput.files.length) {
            uploadResult.innerText = 'Choose a CSV file first.';
            return;
        }
        const formData = new FormData();
        formData.append('file', fileInput.files[0]);
        const response = await fetch('/api/forecasts/upload', { method: 'POST', body: formData });
        const data = await response.json();
        uploadResult.innerText = `Upload status=${data.status}, processed=${data.recordsProcessed}, failed=${data.recordsFailed}`;
        setTimeout(() => window.location.reload(), 1000);
    });
}
