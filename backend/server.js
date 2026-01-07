const express = require('express');
const app = express();
const PORT = process.env.PORT || 3000;

app.get('/health', (req, res) => {
  res.status(200).json({
    status: 'OK',
    timestamp: new Date().toISOString(),
    version: '0.1.0'
  });
});

app.listen(PORT, () => {
  console.log(`Disciplin backend stub running on port ${PORT}`);
  console.log(`Health check: http://localhost:${PORT}/health`);
});
