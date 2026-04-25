<script setup>
import { ref } from 'vue'

const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
</script>

<template>
    <div>
        <h1>用户信息</h1>
    </div>
</template>

<style scoped>

</style>