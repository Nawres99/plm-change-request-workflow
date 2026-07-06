# 03 - transition hooks

Goal: run code on a state change without the service knowing what that code does.
This is the ENOVIA JPO idea: triggers that fire on promote and demote.

Decisions:
- A `TransitionHook` interface with `beforeTransition` (can veto by throwing) and
  `afterTransition` (side effects). Hooks are plain Spring beans, discovered
  automatically and ordered with `@Order`.
- Moved the stage 2 business validation into a `ValidationHook` so all the
  transition logic sits in one place. It runs first.
- Two more hooks: an audit hook (just logs at this stage) and a notification stub
  that logs who it would have told.

Notes:
- The structural check (is this move on the map) stayed in the service. It is not
  really a hook, it is what a transition means.
