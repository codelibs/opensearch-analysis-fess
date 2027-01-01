# Upgrading

## 3.10.2

`fess_traditional_chinese_convert` now finds the converter of
[analysis-stconvert](https://github.com/infinilabs/analysis-stconvert). Before this version the text
passed through unconverted even with that plugin installed.

If analysis-stconvert is installed, reindex (or crawl again) the indices that use this filter.
Otherwise a query is converted while the indexed terms are not. Without analysis-stconvert nothing
changes.
