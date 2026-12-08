const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

Account.hasMany(Hewan, {
  foreignKey: { name: 'account_id', allowNull: false },
  onDelete: 'RESTRICT',
  onUpdate: 'CASCADE'
});
Hewan.belongsTo(Account, {
  foreignKey: { name: 'account_id', allowNull: false },
  onDelete: 'RESTRICT',
  onUpdate: 'CASCADE'
});

const db = { sequelize, Account, Hewan };

async function connectDB() {
  await sequelize.authenticate();
  await sequelize.sync();
}

module.exports = { db, connectDB };
