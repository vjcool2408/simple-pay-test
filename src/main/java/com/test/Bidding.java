// Exercise:
// Complete the given Bidding class that will be used for a bidding system.
package com.test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// This interface has all the agent methods you'll need to do this exercise.
// You should not implement the interface.
interface IAgent {
  // This will return the amount by which the agent wants to increase its bid by
  // (i.e. how much they want to add onto their bid as it stands so far):
  // You should only call this method once per bid. Calling it more than once for
  // a bid
  // may result in errors.
  public int getBidIncrease();

  // a unique id you can use to identify this agent, if necessary:
  public int id();
}

class Bidding {
  private ArrayList<IAgent> agents;
  // Tracks each agent's current total bid; scoped per Bidding run.
  private final Map<IAgent, Integer> totals = new HashMap<>();

  public Bidding(ArrayList<IAgent> agents) {
    this.agents = agents == null ? new ArrayList<>() : new ArrayList<>(agents);
  }

  // Returns the agents that are left at the end of the bidding process.
  public ArrayList<IAgent> run() {
    ArrayList<IAgent> active = new ArrayList<>(agents);
    if (active.isEmpty())
      return active;

    // Initialize totals to 0.
    for (IAgent a : active)
      totals.put(a, 0);

    // Step 1: First agent sets the initial bid (can be 0).
    int maxBid = increaseTo(totals, active.get(0), totals.get(active.get(0)) + safeIncrease(active.get(0)));

    // If only one agent participates, they trivially match the highest (their own)
    // bid.
    if (active.size() == 1)
      return active;

    // Start from the next agent in sequence.
    int i = 1;

    // Main loop:
    // Terminates when either: (a) all remaining agents have totals == maxBid, or
    // (b) no agents remain.
    while (!active.isEmpty()) {
      if (allAtMax(active, maxBid)) {
        return active; // Condition met immediately when all active have matched the highest total bid.
      }

      // Wrap around the circular order.
      if (i >= active.size())
        i = 0;

      IAgent agent = active.get(i);
      int current = totals.get(agent);

      // Rule: Only agents whose total is below the current max need to act. Others
      // are skipped.
      if (current < maxBid) {
        int inc = safeIncrease(agent); // Call exactly once for this bid.
        int newTotal = current + inc;

        // If they fail to match the current highest total, they are forced to withdraw.
        if (newTotal < maxBid) {
          active.remove(i);
          totals.remove(agent);
          // Do not increment i; the next agent shifts into this index.
          continue;
        }

        // They matched or exceeded the highest total; update and possibly raise the
        // bar.
        totals.put(agent, newTotal);
        if (newTotal > maxBid) {
          maxBid = newTotal; // They chose to bid more—this becomes the new target for others.
        }

        // Having acted this turn, move to the next agent.
        i++;
        continue;
      }

      // If this agent already matches max, just move on.
      i++;
    }

    // If all withdrew, return empty list.
    return active;
  }

  // ----- Helpers -----

  private int safeIncrease(IAgent agent) {
    int inc = agent.getBidIncrease();
    // Treat negative increases as zero to avoid undefined behavior; withdrawal is
    // decided by not meeting max.
    return Math.max(0, inc);
  }

  private int increaseTo(Map<IAgent, Integer> totals, IAgent a, int newTotal) {
    totals.put(a, newTotal);
    return newTotal;
  }

  private boolean allAtMax(ArrayList<IAgent> active, int maxBid) {
    for (IAgent a : active) {
      if (totals.getOrDefault(a, 0) != maxBid)
        return false;
    }
    return true;
  }

}

// Implement the sections of code marked TODO above.

// Rules for bidding:
// Agents always bid in sequence, e.g. agent 1 bids first, then agent 2, etc.
// The bidding starts with the first agent deciding on their initial bid (which
// will be returned by `getBidIncrease`). The amount can also be 0.
// The next agent (e.g. agent 2) must then increase their bid so that their
// total bid is as much as any other agent's total bid (which so far is only
// agent 1), or be forced to withdraw from the bidding completely. (if the agent
// has withdrawn, they will be skipped from here onwards). They may also decide
// to bid more, in which case the next agent has to match that higher total bid
// (or withdraw).
// The bidding will come around to agent 1 again if their current total bid does
// not match the highest total bid. The agent must increase their total bid (by
// returning the value they want to increase it by from `getBidIncrease`) so
// that their total bid will match the highest total bid that any other agent
// has put in so far, or withdraw from the bidding. They can also have the
// option to decide to bid more, same as discussed above.
// Keep in mind that the bidding can circle the group of agents more than once,
// depending on if agents up their bids. Each agent who wishes to proceed is
// required to have committed a total bid that is equal to the highest total bid
// made by any other agent, counted over the duration of the bidding process.
// NB: The bidding will end immediately once this condition is met.
// There can be multiple agents left at the end of bidding process, all with the
// same bid. That will be handled by a second bidding process that's outside the
// scope of this exercise.

// Hints:
// - Be sure you understand the above bidding rules clearly.
// - Do not implement a literal solution to the problem, i.e. don't read each
// line on its own and write code just for that part of the requirements.
// Rather, think about it holistically so you can come up with a solution that
// meets all the requirements.
// - No consideration should be paid to performance - clear, readable code is
// more imporant in this exercise.
