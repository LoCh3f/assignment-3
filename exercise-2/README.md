# Odds-and-Evens Tournament

From this directory, run `go run . 8` with Go 1.22 or later. The player
count must be a positive power of two. One player wins automatically.

Each match assigns odds to the first player and evens to the second. Both
players automatically pick a number from 0 to 5, and the parity of the sum
determines the winner.

The coordinator starts one goroutine per match. Each match sends its result
by value over an unbuffered channel. The coordinator collects every result
before advancing the winners in bracket order.
