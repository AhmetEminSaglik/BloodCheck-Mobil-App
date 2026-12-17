class TooManyLoginAttemptsException implements Exception {
  static const String msg =
      "Too many failed login attempts. Please try again later.";

  @override
  String toString() => msg;
}
