const axios = require('axios');

const scriptURL = 'https://script.google.com/macros/s/AKfycbzVgdFTdzxlUD512_eTA-DafbmlTjBKS9wshUN3SkjV1edb3ItkYJgD6otNscmZrSOr/exec';

// Function to get public IP and log it
async function logIP() {
    try {
        // Get public IP
        const ipResponse = await axios.get('https://api.ipify.org?format=json');
        const ip = ipResponse.data.ip;

        // Send IP to Google Sheets (Server will prevent duplicates)
        const formData = new URLSearchParams();
        formData.append('ip', ip);
        formData.append('timestamp', new Date().toISOString());

        const response = await axios.post(scriptURL, formData);

        console.log('✅ IP Logged:', ip, '-', new Date().toLocaleString());

    } catch (error) {
        console.error('❌ Error:', error.message);
    }
}

// Run the function immediately
logIP();

// Schedule to run every 4 hours (14400000 milliseconds)
setInterval(logIP, 4 * 60 * 60 * 1000);
