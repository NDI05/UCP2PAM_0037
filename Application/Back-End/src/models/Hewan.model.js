const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Hewan = sequelize.define('Hewan', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  account_id: {
    type: DataTypes.UUID,
    allowNull: false
  },
  nama: {
    type: DataTypes.STRING,
    allowNull: false
  },
  jenis: {
    type: DataTypes.STRING,
    allowNull: false
  },
  tanggal_lahir: {
    type: DataTypes.DATEONLY, 
    allowNull: true 
  },
  harga: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  status: {
    type: DataTypes.ENUM('tersedia', 'terjual'),
    defaultValue: 'tersedia'
  }
});

Hewan.prototype.toJSON = function toJSON() {
  const values = { ...this.get() };
  delete values.account_id;
  return values;
};

module.exports = Hewan;
