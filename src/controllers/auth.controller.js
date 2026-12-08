const AuthService = require('../services/auth.service');

exports.register = async (req, res) => {
  try {
    const user = await AuthService.register(req.body);
    res.status(201).json({ success: true, message: 'Registrasi Berhasil', data: user });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
};

exports.login = async (req, res) => {
  try {
    const { email, password } = req.body;
    const result = await AuthService.login(email, password);
    res.status(200).json({ success: true, message: 'Login Berhasil', ...result });
  } catch (error) {
    res.status(401).json({ success: false, message: error.message });
  }
};

exports.me = async (req, res) => {
  try {
    const user = await AuthService.getProfile(req.user.id);
    res.status(200).json({ success: true, message: 'Profil berhasil diambil', data: user });
  } catch (error) {
    res.status(404).json({ success: false, message: error.message });
  }
};