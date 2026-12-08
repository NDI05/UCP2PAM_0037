const { db } = require('../models');
const { HttpError } = require('../http/error');

function ownedFields(payload) {
  const fields = { ...payload };
  delete fields.account_id;
  delete fields.owner;
  return fields;
}

class HewanService {
  static async create(payload, ownerId) {
    return db.Hewan.create({ ...ownedFields(payload), account_id: ownerId });
  }

  static async getAll(ownerId) {
    return db.Hewan.findAll({
      where: { account_id: ownerId },
      order: [['createdAt', 'DESC'], ['id', 'DESC']]
    });
  }

  static async getById(id, ownerId, options = {}) {
    const hewan = await db.Hewan.findOne({
      where: { id, account_id: ownerId },
      ...options
    });
    if (!hewan) throw new HttpError(404, 'Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload, ownerId) {
    return db.sequelize.transaction(async (transaction) => {
      const hewan = await this.getById(id, ownerId, {
        transaction,
        lock: transaction.LOCK.UPDATE
      });
      return hewan.update(ownedFields(payload), { transaction });
    });
  }

  static async delete(id, ownerId) {
    const deleted = await db.Hewan.destroy({ where: { id, account_id: ownerId } });
    if (!deleted) throw new HttpError(404, 'Hewan tidak ditemukan');
  }
}

module.exports = HewanService;
