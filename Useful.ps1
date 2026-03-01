$body = @{
    id = "1"
    bookName = "Core Java 17"
    author = "vigneshwaran"
    price = 400
} | ConvertTo-Json

Invoke-RestMethod -Method POST `
  -Uri "http://localhost:8080/api/books" `
  -ContentType "application/json" `
  -Body $body

  #-------------- PUT METHOD --------------------

  $body = @{
    id = "1"
    bookName = "Core Java 21"
    author = "vigneshwaran Kandasamy"
    price = 400
} | ConvertTo-Json

Invoke-RestMethod -Method PUT `
  -Uri "http://localhost:8080/api/books/1" `
  -ContentType "application/json" `
  -Body $body

#------------------DELETE METHOD ----------------

Invoke-RestMethod -Method DELETE -Uri "http://localhost:8080/api/books/3"