
#include "headers/LinuxTerminalController.h"

#include <poll.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/ioctl.h>
#include <termios.h>
#include <unistd.h>

static int getCursorPosition(int* x, int* y) {
  struct termios oldTermios;
  struct termios newTermios;

  if (tcgetattr(STDIN_FILENO, &oldTermios) == -1) {
    return -1;
  }

  newTermios = oldTermios;

  newTermios.c_lflag &= ~(ICANON | ECHO);
  newTermios.c_cc[VMIN] = 0;
  newTermios.c_cc[VTIME] = 0;

  if (tcsetattr(STDIN_FILENO, TCSANOW, &newTermios) == -1) {
    return -1;
  }

  printf("\033[6n");
  fflush(stdout);

  char buffer[32];
  int i = 0;
  char ch;

  while (i < (int)sizeof(buffer) - 1) {
    struct pollfd pfd;

    pfd.fd = STDIN_FILENO;
    pfd.events = POLLIN;
    pfd.revents = 0;

    int ready = poll(&pfd, 1, 500);

    if (ready <= 0) {
      break;
    }

    if (read(STDIN_FILENO, &ch, 1) != 1) {
      break;
    }

    buffer[i++] = ch;

    if (ch == 'R') {
      break;
    }
  }

  buffer[i] = '\0';

  tcsetattr(STDIN_FILENO, TCSANOW, &oldTermios);

  int row, col;
  if (sscanf(buffer, "\033[%d;%dR", &row, &col) != 2) {
    return -1;
  }

  *x = col - 1;
  *y = row - 1;

  return 0;
}

JNIEXPORT void JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_nativeClearScreen(
    JNIEnv* env, jobject obj) {
  printf("\033[2J\033[H");
  fflush(stdout);
}

JNIEXPORT void JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_nativeGotoxy(
    JNIEnv* env, jobject obj, jint x, jint y) {
  printf("\033[%d;%dH", y + 1, x + 1);
  fflush(stdout);
}

JNIEXPORT jint JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_nativeReadKey(
    JNIEnv* env, jobject obj, jboolean show) {
  struct termios oldTermios;
  struct termios newTermios;
  unsigned char ch;

  if (tcgetattr(STDIN_FILENO, &oldTermios) == -1) {
    return -1;
  }

  newTermios = oldTermios;
  newTermios.c_lflag &= ~ICANON;

  if (show) {
    newTermios.c_lflag |= ECHO;
  } else {
    newTermios.c_lflag &= ~ECHO;
  }

  newTermios.c_cc[VMIN] = 1;
  newTermios.c_cc[VTIME] = 0;

  if (tcsetattr(STDIN_FILENO, TCSANOW, &newTermios) == -1) {
    return -1;
  }

  ssize_t result = read(STDIN_FILENO, &ch, 1);
  tcsetattr(STDIN_FILENO, TCSANOW, &oldTermios);

  if (result != 1) {
    return -1;
  }

  return (jint)ch;
}

JNIEXPORT jint JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_getCursorXPosition(
    JNIEnv* env, jobject obj) {
  int x, y;

  if (getCursorPosition(&x, &y) == -1) {
    return -1;
  }

  return x;
}

JNIEXPORT jint JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_getCursorYPosition(
    JNIEnv* env, jobject obj) {
  int x, y;

  if (getCursorPosition(&x, &y) == -1) {
    return -1;
  }

  return y;
}

JNIEXPORT jint JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_getWindowWidth(
    JNIEnv* env, jobject obj) {
  struct winsize ws;
  if (ioctl(STDOUT_FILENO, TIOCGWINSZ, &ws) == -1) {
    return -1;
  }

  return ws.ws_col;
}

JNIEXPORT jint JNICALL
Java_com_emperor_nekron_libs_terminal_natives_LinuxTerminalController_getWindowHeight(
    JNIEnv* env, jobject obj) {
  struct winsize ws;
  if (ioctl(STDOUT_FILENO, TIOCGWINSZ, &ws) == -1) {
    return -1;
  }

  return ws.ws_row;
}
