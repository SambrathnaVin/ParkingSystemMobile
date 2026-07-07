import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/models.dart';
import 'api_service.dart';

class AuthProvider extends ChangeNotifier {
  String? _token;
  String? _role;
  String? _fullName;
  String? _email;
  bool _loading = false;

  String? get token    => _token;
  String? get role     => _role;
  String? get fullName => _fullName;
  String? get email    => _email;
  bool   get loading   => _loading;
  bool   get isLoggedIn => _token != null;

  bool get isAdmin    => _role == 'ROLE_ADMIN';
  bool get isOperator => _role == 'ROLE_OPERATOR' || _role == 'ROLE_ADMIN';
  bool get isUser     => _role == 'ROLE_USER';

  // Load saved session on app start
  Future<void> loadFromStorage() async {
    final prefs = await SharedPreferences.getInstance();
    _token    = prefs.getString('token');
    _role     = prefs.getString('role');
    _fullName = prefs.getString('fullName');
    _email    = prefs.getString('email');
    if (_token != null) ApiService().setToken(_token!);
    notifyListeners();
  }

  Future<String?> login(String email, String password) async {
    _loading = true;
    notifyListeners();
    try {
      final res = await ApiService().login(email: email, password: password);
      await _saveSession(res);
      return null; // null = success
    } catch (e) {
      _loading = false;
      notifyListeners();
      return e.toString().replaceAll('Exception: ', '');
    }
  }

  Future<String?> register(String fullName, String email, String password) async {
    _loading = true;
    notifyListeners();
    try {
      final res = await ApiService().register(
          fullName: fullName, email: email, password: password);
      await _saveSession(res);
      return null;
    } catch (e) {
      _loading = false;
      notifyListeners();
      return e.toString().replaceAll('Exception: ', '');
    }
  }

  Future<void> logout() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
    _token = null;
    _role  = null;
    _fullName = null;
    _email = null;
    ApiService().clearToken();
    notifyListeners();
  }

  Future<void> _saveSession(AuthResponse res) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('token',    res.token);
    await prefs.setString('role',     res.role);
    await prefs.setString('fullName', res.fullName);
    await prefs.setString('email',    res.email);

    _token    = res.token;
    _role     = res.role;
    _fullName = res.fullName;
    _email    = res.email;
    _loading  = false;

    ApiService().setToken(res.token);
    notifyListeners();
  }
}
