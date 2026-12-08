const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const validate = require('../../middlewares/validate.middleware');
const hewan = require('../../validations/hewan.validation');

router.use(authMiddleware);

router.get('/', hewanController.getMany);
router.get('/:id', hewan.id, validate, hewanController.getOne);
router.post('/', hewan.createHewan, validate, hewanController.create);
router.put('/:id', hewan.id, hewan.updateHewan, validate, hewanController.update);
router.delete('/:id', hewan.id, validate, hewanController.remove);

module.exports = router;
