<template>
  <div class="container">
    <section class="panel dashboard-shell">
      <aside class="side">
        <h3 class="title">个人中心</h3>
        <router-link class="entry" to="/dashboard">个人资料</router-link>
        <router-link class="entry" to="/dashboard/clubs">我的社团</router-link>
      </aside>
      <main class="content">
        <router-view />
      </main>
    </section>
  </div>
</template>

<style scoped>
.dashboard-shell {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: 18px;
  padding: 18px;
}

.side {
  border-right: 1px solid var(--line-soft);
  padding-right: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.title {
  margin: 0 0 8px;
}

.entry {
  color: var(--text-subtle);
  border-radius: 10px;
  padding: 9px 10px;
  background: #f1f5fb;
  border: 1px solid transparent;
}

.entry.router-link-active {
  color: var(--accent-strong);
  border-color: #d8e6ff;
  background: #eaf2ff;
}

.content {
  min-width: 0;
}

@media (max-width: 900px) {
  .dashboard-shell {
    grid-template-columns: 1fr;
    padding: 12px;
  }

  .side {
    border-right: 0;
    border-bottom: 1px solid var(--line-soft);
    padding-bottom: 12px;
    padding-right: 0;
  }
}
</style>
