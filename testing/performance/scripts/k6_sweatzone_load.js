import http from 'k6/http'
import { check, sleep } from 'k6'

const BASE_URL = __ENV.API_BASE_URL || 'http://localhost/SweatZone/'
const WEB_URL = __ENV.WEB_BASE_URL || 'http://localhost:5173/'

export const options = {
  vus: Number(__ENV.K6_VUS || 5),
  duration: __ENV.K6_DURATION || '30s',
  thresholds: {
    http_req_duration: ['p(95)<800'],
    http_req_failed: ['rate<0.05'],
  },
}

export default function () {
  const exRes = http.get(`${BASE_URL}get_workout_exercises.php?target_muscle=chest&difficulty=beginner`)
  check(exRes, {
    'exercises API status 200': (r) => r.status === 200,
  })

  const mealsRes = http.get(`${BASE_URL}meals/get_meals.php?goal=Build%20Muscle&is_vegetarian=0`)
  check(mealsRes, {
    'meals API status 200': (r) => r.status === 200,
  })

  const libRes = http.get(`${BASE_URL}workouts/get_library.php`)
  check(libRes, {
    'library API status 200': (r) => r.status === 200,
  })

  if (__ENV.TEST_WEB === '1') {
    const webRes = http.get(WEB_URL)
    check(webRes, { 'web landing 200': (r) => r.status === 200 })
  }

  sleep(1)
}
