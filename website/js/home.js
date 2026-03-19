document.addEventListener('DOMContentLoaded', async () => {
    const userId = Auth.getUserId();
    const userName = Auth.getUserName();

    if (!userId) return;

    // Set Welcome Name
    if (userName) {
        document.getElementById('welcomeUser').textContent = `Welcome back, ${userName}!`;
    }

    try {
        // Fetch Overall Progress
        const progress = await API.getProgress(userId);
        if (progress.status === 'success') {
            const accuracy = Math.round(progress.overall_accuracy || 0);
            updateStat('accuracyVal', `${accuracy}%`);
            const bar = document.getElementById('accuracyBar');
            if (bar) {
                bar.style.width = `${accuracy}%`;
                bar.style.background = getAccuracyColor(accuracy);
            }
        }

        // Fetch Stats
        const statsRes = await API.getExerciseStats(userId);
        if (statsRes.status === 'success') {
            updateStat('streakVal', statsRes.streak || 0);
            updateStat('durationVal', `${(statsRes.total_duration / 60).toFixed(1)}h`);
            updateStat('xpVal', statsRes.total_xp || 0);
        }

    } catch (error) {
        console.error('Error loading home data:', error);
    }
});

function updateStat(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
}
