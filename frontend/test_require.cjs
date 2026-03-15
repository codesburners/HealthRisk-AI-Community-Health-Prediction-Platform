try {
    const tailwindcss = require('tailwindcss');
    console.log('Successfully required tailwindcss');
} catch (e) {
    console.error('Failed to require tailwindcss:', e.message);
}
