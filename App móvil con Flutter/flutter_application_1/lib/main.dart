import 'package:flutter/material.dart';

void main(List<String> args) {
  runApp(principal());
}

class principal extends StatelessWidget {
  const principal({super.key});

  @override
Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      home: Scaffold(
        appBar: AppBar(
          title: Text("Mi primera app"),
        ),
        body: Center(
          child: Text("Hola mundo"),
        ),
      ),
    );
  }
}