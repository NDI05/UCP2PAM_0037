const express = require('express');
const environment = require('./config/environment');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');
const { HttpError, sendError } = require('./http/error');

const app = express();
app.use(express.json());
app.get('/health', async (req, res) => {
  try {
    await db.sequelize.authenticate();
    
    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });
  } catch {
    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString()
    });
  }
});
app.use('/api/v1', routes);
app.use((req, res, next) => next(new HttpError(404, 'Rute tidak ditemukan')));
app.use(sendError);

async function start() {
  try {
    await connectDB();
    const server = app.listen(environment.port, environment.host, () => {
      console.log(`TernakKu API siap di http://${environment.host}:${environment.port}`);
    });
    server.once('error', async (error) => {
      console.error('Server tidak dapat dibuka:', error.code);
      await db.sequelize.close();
      process.exitCode = 1;
    });
  } catch {
    console.error('MySQL tidak tersedia atau skema TernakKu belum dapat disiapkan.');
    await db.sequelize.close();
    process.exitCode = 1;
  }
}

if (require.main === module) {
  start();
}

module.exports = app;
