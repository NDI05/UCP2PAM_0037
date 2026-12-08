const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

const db = { sequelize, Account, Hewan };

async function connectDB() {
  await sequelize.authenticate();
  await sequelize.sync();
}

module.exports = { db, connectDB };
