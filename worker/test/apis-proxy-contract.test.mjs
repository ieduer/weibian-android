import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import test from 'node:test';

const worker = readFileSync(new URL('../src/index.js', import.meta.url), 'utf8');
const config = readFileSync(new URL('../wrangler.toml', import.meta.url), 'utf8');
const client = readFileSync(new URL('../../app/src/main/java/net/bdfz/weibian/network/ApiClient.kt', import.meta.url), 'utf8');
const build = readFileSync(new URL('../../app/build.gradle.kts', import.meta.url), 'utf8');

test('native app calls only the same-product AI proxy', () => {
  assert.match(client, /aiGatewayUrl\.trimEnd\('\/'\) \+ "\/api\/ai"/);
  assert.doesNotMatch(client, /apis\.bdfz\.net/);
  assert.doesNotMatch(client, /X-Internal-Token|APIS_CALLER_TOKEN/);
  assert.match(build, /AI_GATEWAY_URL", "\\"https:\/\/weibian\.bdfz\.net\\""/);
  assert.match(build, /versionCode = 9/);
});

test('content Worker proxy is APIS binding-only and fail-closed', () => {
  assert.match(worker, /request\.method !== 'POST'/);
  assert.match(worker, /env\.APIS\.fetch\('https:\/\/apis\.bdfz\.net\/'/);
  assert.match(worker, /env\.APIS_CALLER_TOKEN/);
  assert.match(worker, /'X-Project-Name': 'weibian'/);
  assert.doesNotMatch(worker, /(?<!\.)(?<![A-Za-z])fetch\(['"]https:\/\/apis\.bdfz\.net/);
  assert.match(config, /binding = "APIS"\s+service = "apis"/s);
});

test('native explain and grading use supported tasks without clipping the submitted text', async () => {
  const { default: app } = await import('../src/index.js');
  const body = JSON.stringify({ prompt: '章句'.repeat(1000) + '最后一句' });
  for (const [name, expected] of [['explain','chat'],['grading','feedback'],['chat','chat'],['unknown',null]]) {
    let calls = 0;
    const env = { APIS_CALLER_TOKEN: 'fixture', APIS: { fetch: async (_, options) => {
      calls++;
      assert.equal(options.headers['X-Task-Type'], expected);
      assert.equal(new TextDecoder().decode(options.body),body);
      return Response.json({answer:'答'.repeat(1500)+'结尾'});
    }}};
    const r = await app.fetch(new Request('https://weibian.bdfz.net/api/ai', {
      method:'POST', headers:{'X-Task-Type':name,'Content-Type':'application/json'}, body
    }), env);
    assert.equal(calls, expected ? 1 : 0);
    assert.equal(r.status,expected ? 200 : 400);
    if (expected) assert.equal((await r.json()).answer,'答'.repeat(1500)+'结尾');
  }
});
