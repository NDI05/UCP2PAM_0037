const { db } = require('../models');
const { HttpError } = require('../http/error');

class HewanService {
  static async create(payload) {
    return db.Hewan.create(payload);
  }

  static async getAll() {
    return db.Hewan.findAll({ order: [['createdAt', 'DESC'], ['id', 'DESC']] });
  }

  static async getById(id, options = {}) {
    const hewan = await db.Hewan.findByPk(id, options);
    if (!hewan) throw new HttpError(404, 'Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload) {
    return db.sequelize.transaction(async (transaction) => {
      const hewan = await this.getById(id, { transaction, lock: transaction.LOCK.UPDATE });
      return hewan.update(payload, { transaction });
    });
  }

  static async delete(id) {
    const deleted = await db.Hewan.destroy({ where: { id } });
    if (!deleted) throw new HttpError(404, 'Hewan tidak ditemukan');
  }
}

module.exports = HewanService;
