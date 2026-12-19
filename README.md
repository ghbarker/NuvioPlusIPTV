# Sports Hub card backgrounds

TV report, December 19, 2026. Both ends of Ravens at Steelers showed gold. The reverse fixture and Commanders at Vikings had the same problem.

These are Android renders of the card backgrounds in isolation. The test used the TV app's 64-pixel ESPN logo requests, existing logo sampler, proposed team colour selection and standard Gradient card math. Android Canvas drew the generated linear and radial stops at 400 × 212. The test omits the badges, clock and team crests so the entire background can be compared.

| Game | Before | After |
| --- | --- | --- |
| Baltimore at Pittsburgh | ![Before](before-BAL.png) | ![After](after-BAL.png) |
| Pittsburgh at Baltimore | ![Before](before-PIT.png) | ![After](after-PIT.png) |
| Washington at Minnesota | ![Before](before-WSH.png) | ![After](after-WSH.png) |

| Team | Sampled logo | ESPN primary | ESPN alternate | Selected |
| --- | --- | --- | --- | --- |
| Baltimore | #A78020 | #29126F | #000000 | #29126F |
| Pittsburgh | #FFB90A | #000000 | #FFB612 | #FFB612 |
| Washington | #F4AC00 | #5A1414 | #FFB612 | #5A1414 |
| Minnesota | #D5A627 | #4F2683 | #FFC62F | #4F2683 |

The card renderer adjusts brightness and saturation after choosing the input colours. Both runs used the same renderer. Inputs came from the [team feed](https://site.api.espn.com/apis/site/v2/sports/football/nfl/teams). Tests used a headless Android TV API 36 emulator.
