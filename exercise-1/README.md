# Smart Home Alarm System

From this directory, run `gradle run` with JDK 21. Enter one command per line.

| Input | Action |
| --- | --- |
| `1234` | Enter the default keypad PIN |
| `motion` | Trigger the motion sensor |
| `door` | Trigger the door/window sensor |
| `quit` | Close the simulation |

The app prints state changes and siren activity. Set the demo PIN and delays in
[`application.conf`](src/main/resources/application.conf). The default exit delay
is 30 seconds and the default entry delay is 15 seconds.

Enter the PIN to start the exit delay and wait for `Armed`. Enter `door` to start
the entry delay. Enter the PIN during that delay to disarm, or let it expire to
activate the siren and then enter the PIN to silence it. When a PIN and a timeout
arrive together, the controller handles them in mailbox order.
