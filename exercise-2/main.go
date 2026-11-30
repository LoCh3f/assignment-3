package main

import (
	"fmt"
	"math/rand"
	"os"
	"strconv"
	"time"
)

type matchResult struct {
	position   int
	oddPlayer  int
	evenPlayer int
	oddPick    int
	evenPick   int
	winner     int
}

func main() {
	if len(os.Args) != 2 {
		fmt.Fprintln(os.Stderr, "Usage: go run . <player-count>")
		os.Exit(2)
	}

	playerCount, err := strconv.Atoi(os.Args[1])
	if err != nil || playerCount < 1 || playerCount&(playerCount-1) != 0 {
		fmt.Fprintln(os.Stderr, "Player count must be a positive power of two.")
		os.Exit(2)
	}

	runTournament(playerCount)
}

func runTournament(playerCount int) {
	players := make([]int, playerCount)
	for i := range players {
		players[i] = i + 1
	}

	seeds := rand.New(rand.NewSource(time.Now().UnixNano()))
	for round := 1; len(players) > 1; round++ {
		matches := make([]matchResult, len(players)/2)
		results := make(chan matchResult)
		for position := range matches {
			go playMatch(results, position, players[2*position], players[2*position+1], seeds.Int63())
		}

		for range matches {
			result := <-results
			matches[result.position] = result
		}

		fmt.Printf("Round %d (%d players)\n", round, len(players))
		nextRound := make([]int, len(matches))
		for i, match := range matches {
			fmt.Printf("  Match %d | Player %d (odds) picked %d, player %d (evens) picked %d. Player %d wins.\n",
				i+1, match.oddPlayer, match.oddPick, match.evenPlayer, match.evenPick, match.winner)
			nextRound[i] = match.winner
		}
		players = nextRound
	}

	fmt.Printf("Champion: player %d\n", players[0])
}

func playMatch(results chan<- matchResult, position, oddPlayer, evenPlayer int, seed int64) {
	random := rand.New(rand.NewSource(seed))
	oddPick, evenPick := random.Intn(6), random.Intn(6)
	winner := evenPlayer
	if (oddPick+evenPick)%2 != 0 {
		winner = oddPlayer
	}
	results <- matchResult{
		position:   position,
		oddPlayer:  oddPlayer,
		evenPlayer: evenPlayer,
		oddPick:    oddPick,
		evenPick:   evenPick,
		winner:     winner,
	}
}
