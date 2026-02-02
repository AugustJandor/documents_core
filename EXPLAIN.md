EXPLAIN ANALYZE select
d1_0.id,
d1_0.updated,
d1_0.status,
d1_0.author,
d1_0.name
from
data.documents d1_0
where
d1_0.status in ('DRAFT')
and (
lower(d1_0.author) like lower('Author%')
)
and d1_0.updated between '2026-01-31 00:00:00' and '2026-02-02 23:59:59'

Проиндексированы все основные поисковые поля по документам - статус, автор, дата обновления. Все индексы B-tree.